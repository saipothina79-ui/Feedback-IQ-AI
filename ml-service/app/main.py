from __future__ import annotations

from fastapi import FastAPI
from pydantic import BaseModel, Field
from vaderSentiment.vaderSentiment import SentimentIntensityAnalyzer
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.cluster import KMeans
import numpy as np
import re

app = FastAPI(title="FeedbackIQ ML Service", version="1.0.0")

analyzer = SentimentIntensityAnalyzer()

URGENCY_CUES = {
    "urgent", "asap", "immediately", "refund", "chargeback", "lawsuit", "broken",
    "crash", "cannot", "can't", "won't", "error", "fails", "failure", "blocked",
    "unusable", "down", "outage", "critical", "data loss", "lost", "security",
    "breach", "hack", "fraud"
}

def clean_text(text: str) -> str:
    text = text.strip()
    text = re.sub(r"\s+", " ", text)
    return text

def sentiment_label(compound: float) -> str:
    if compound >= 0.2:
        return "positive"
    if compound <= -0.2:
        return "negative"
    return "neutral"

def extract_keywords(texts: list[str], top_k: int = 6) -> list[list[str]]:
    vectorizer = TfidfVectorizer(
        stop_words="english",
        ngram_range=(1, 2),
        max_features=2000
    )
    X = vectorizer.fit_transform(texts)
    features = np.array(vectorizer.get_feature_names_out())
    results: list[list[str]] = []
    for i in range(X.shape[0]):
        row = X.getrow(i).toarray().ravel()
        if row.sum() == 0:
            results.append([])
            continue
        top_idx = row.argsort()[-top_k:][::-1]
        results.append([features[j] for j in top_idx if row[j] > 0])
    return results

def compute_urgency(text: str, compound: float) -> float:
    t = text.lower()
    cue_hits = sum(1 for cue in URGENCY_CUES if cue in t)
    # sentiment intensity + cue words -> 0..1
    intensity = min(1.0, abs(compound))
    cue_boost = min(1.0, cue_hits / 4.0)
    urgency = 0.55 * intensity + 0.45 * cue_boost
    return float(max(0.0, min(1.0, urgency)))

class AnalyzeRequest(BaseModel):
    text: str = Field(..., min_length=3, max_length=5000)

class AnalyzeResponse(BaseModel):
    sentiment_score: float
    sentiment_label: str
    urgency_score: float
    keywords: list[str]

class ClusterRequest(BaseModel):
    texts: list[str] = Field(..., min_length=2)
    k: int = Field(6, ge=2, le=12)

class ClusterItem(BaseModel):
    cluster_id: int
    size: int
    top_terms: list[str]

class ClusterResponse(BaseModel):
    labels: list[int]
    clusters: list[ClusterItem]

@app.get("/health")
def health():
    return {"status": "ok"}

@app.post("/analyze", response_model=AnalyzeResponse)
def analyze(req: AnalyzeRequest):
    text = clean_text(req.text)
    scores = analyzer.polarity_scores(text)
    compound = float(scores["compound"])
    label = sentiment_label(compound)
    keywords = extract_keywords([text], top_k=6)[0]
    urgency = compute_urgency(text, compound)
    return AnalyzeResponse(
        sentiment_score=compound,
        sentiment_label=label,
        urgency_score=urgency,
        keywords=keywords,
    )

@app.post("/cluster", response_model=ClusterResponse)
def cluster(req: ClusterRequest):
    texts = [clean_text(t) for t in req.texts if t and t.strip()]
    if len(texts) < 2:
        return ClusterResponse(labels=[], clusters=[])

    k = min(req.k, max(2, len(texts)))
    vectorizer = TfidfVectorizer(stop_words="english", ngram_range=(1, 2), max_features=4000)
    X = vectorizer.fit_transform(texts)

    model = KMeans(n_clusters=k, n_init="auto", random_state=42)
    labels = model.fit_predict(X).tolist()

    features = np.array(vectorizer.get_feature_names_out())
    clusters: list[ClusterItem] = []

    for cid in range(k):
        idx = np.where(np.array(labels) == cid)[0]
        size = int(len(idx))
        if size == 0:
            clusters.append(ClusterItem(cluster_id=cid, size=0, top_terms=[]))
            continue

        centroid = model.cluster_centers_[cid]
        top = centroid.argsort()[-8:][::-1]
        top_terms = [features[i] for i in top if centroid[i] > 0][:8]
        clusters.append(ClusterItem(cluster_id=cid, size=size, top_terms=top_terms))

    clusters.sort(key=lambda c: c.size, reverse=True)
    return ClusterResponse(labels=labels, clusters=clusters)
