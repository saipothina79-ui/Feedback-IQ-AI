import React, { useEffect, useMemo, useState } from "react";
import { createFeedback, getStats, listFeedback, rebuildClusters, type FeedbackItem, type Stats, type ClusterResponse } from "../lib/api";
import { PieChart, Pie, Tooltip, ResponsiveContainer } from "recharts";

type Toast = { kind: "ok" | "err"; msg: string };

function sentimentPill(label?: string | null) {
  const v = (label || "unknown").toLowerCase();
  const cls = v === "positive" ? "positive" : v === "negative" ? "negative" : "neutral";
  return <span className={`pill ${cls}`}>{v}</span>;
}

function formatPct(v?: number | null) {
  if (typeof v !== "number") return "-";
  return `${Math.round(v * 100)}%`;
}

export default function App() {
  const [text, setText] = useState("");
  const [source, setSource] = useState("app-review");
  const [productArea, setProductArea] = useState("mobile");
  const [loading, setLoading] = useState(false);

  const [q, setQ] = useState("");
  const [sentiment, setSentiment] = useState("");
  const [minUrgency, setMinUrgency] = useState<number | "">("");

  const [items, setItems] = useState<FeedbackItem[]>([]);
  const [stats, setStats] = useState<Stats | null>(null);
  const [clusters, setClusters] = useState<ClusterResponse | null>(null);

  const [toast, setToast] = useState<Toast | null>(null);

  async function refresh() {
    const minU = typeof minUrgency === "number" ? minUrgency : undefined;
    const [it, st] = await Promise.all([
      listFeedback({ q: q || undefined, sentiment: sentiment || undefined, minUrgency: minU }),
      getStats(),
    ]);
    setItems(it);
    setStats(st);
  }

  useEffect(() => {
    refresh().catch((e) => setToast({ kind: "err", msg: e.message }));
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const sentimentChart = useMemo(() => {
    if (!stats) return [];
    const entries = Object.entries(stats.sentimentCounts || {});
    return entries.map(([name, value]) => ({ name, value }));
  }, [stats]);

  async function onSubmit(e: React.FormEvent) {
    e.preventDefault();
    if (text.trim().length < 3) return;

    setLoading(true);
    try {
      await createFeedback({ text, source, productArea });
      setText("");
      setToast({ kind: "ok", msg: "Saved. Analysis ran automatically." });
      await refresh();
    } catch (err: any) {
      setToast({ kind: "err", msg: err?.message || "Request failed" });
    } finally {
      setLoading(false);
      window.setTimeout(() => setToast(null), 3500);
    }
  }

  async function onRebuildClusters() {
    setLoading(true);
    try {
      const resp = await rebuildClusters(6);
      setClusters(resp);
      setToast({ kind: "ok", msg: "Clusters rebuilt." });
      await refresh();
    } catch (err: any) {
      setToast({ kind: "err", msg: err?.message || "Cluster rebuild failed" });
    } finally {
      setLoading(false);
      window.setTimeout(() => setToast(null), 3500);
    }
  }

  return (
    <div className="container">
      <div className="header">
        <div>
          <h1 className="h1">FeedbackIQ</h1>
          <p className="subtitle">Product feedback → sentiment, themes, urgency, and clusters (Java + TypeScript + ML microservice)</p>
        </div>
        <div className="muted">Local UI: :3000 • API: :8080 • ML: :8000</div>
      </div>

      {toast && (
        <div className="card" style={{ borderColor: toast.kind === "ok" ? "#b7ebc6" : "#ffd0d0", marginBottom: 12 }}>
          <strong>{toast.kind === "ok" ? "Done:" : "Error:"}</strong> {toast.msg}
        </div>
      )}

      <div className="grid">
        <div className="card">
          <div className="sectionTitle">New feedback</div>
          <form onSubmit={onSubmit}>
            <div className="row">
              <div>
                <div className="label">Source</div>
                <select className="select" value={source} onChange={(e) => setSource(e.target.value)}>
                  <option value="app-review">App review</option>
                  <option value="support-ticket">Support ticket</option>
                  <option value="survey">Survey</option>
                  <option value="social">Social</option>
                </select>
              </div>
              <div>
                <div className="label">Product area</div>
                <input className="input" value={productArea} onChange={(e) => setProductArea(e.target.value)} placeholder="e.g., checkout, mobile, billing" />
              </div>
            </div>

            <div className="row1" style={{ marginTop: 10 }}>
              <div>
                <div className="label">Feedback text</div>
                <textarea className="textarea" value={text} onChange={(e) => setText(e.target.value)} placeholder="Paste a review, ticket text, or survey response..." />
              </div>
              <button className="button" disabled={loading || text.trim().length < 3} type="submit">
                {loading ? "Working..." : "Save + Analyze"}
              </button>
              <div className="muted">Analysis runs in the ML service and is stored with the feedback record.</div>
            </div>
          </form>

          <div style={{ marginTop: 16 }}>
            <div className="sectionTitle">Snapshot</div>
            <div style={{ height: 220 }}>
              <ResponsiveContainer width="100%" height="100%">
                <PieChart>
                  <Pie data={sentimentChart} dataKey="value" nameKey="name" outerRadius={80} />
                  <Tooltip />
                </PieChart>
              </ResponsiveContainer>
            </div>
            <div className="muted">Sentiment distribution across stored feedback.</div>
          </div>
        </div>

        <div>
          <div className="card" style={{ marginBottom: 16 }}>
            <div className="sectionTitle">Explore</div>
            <div className="toolbar">
              <input className="input search" value={q} onChange={(e) => setQ(e.target.value)} placeholder="Search text..." />
              <select className="select" value={sentiment} onChange={(e) => setSentiment(e.target.value)} style={{ width: 170 }}>
                <option value="">All sentiment</option>
                <option value="positive">Positive</option>
                <option value="neutral">Neutral</option>
                <option value="negative">Negative</option>
              </select>
              <select className="select" value={minUrgency as any} onChange={(e) => setMinUrgency(e.target.value === "" ? "" : Number(e.target.value))} style={{ width: 190 }}>
                <option value="">Any urgency</option>
                <option value="0.34">Urgency ≥ 34%</option>
                <option value="0.67">Urgency ≥ 67%</option>
              </select>
              <button className="smallBtn" onClick={() => refresh().catch((e) => setToast({ kind: "err", msg: e.message }))}>Apply</button>
              <button className="smallBtn" onClick={() => { setQ(""); setSentiment(""); setMinUrgency(""); refresh().catch(() => {}); }}>Reset</button>
              <button className="smallBtn" onClick={onRebuildClusters} disabled={loading}>Rebuild clusters</button>
            </div>

            <table className="table">
              <thead>
                <tr>
                  <th style={{ width: 115 }}>Sentiment</th>
                  <th style={{ width: 110 }}>Urgency</th>
                  <th>Feedback</th>
                  <th style={{ width: 160 }}>Keywords</th>
                  <th style={{ width: 70 }}>Cluster</th>
                </tr>
              </thead>
              <tbody>
                {items.map((it) => (
                  <tr key={it.id}>
                    <td>{sentimentPill(it.sentimentLabel)}</td>
                    <td>{formatPct(it.urgencyScore)}</td>
                    <td>
                      <div style={{ fontWeight: 700 }}>{it.source}{it.productArea ? ` • ${it.productArea}` : ""}</div>
                      <div style={{ color: "#374151" }}>{it.text}</div>
                      <div className="muted">{new Date(it.createdAt).toLocaleString()}</div>
                    </td>
                    <td>
                      <div className="badges">
                        {(it.keywords || []).slice(0, 6).map((k) => <span className="badge" key={k}>{k}</span>)}
                      </div>
                    </td>
                    <td>{typeof it.clusterId === "number" ? it.clusterId : "-"}</td>
                  </tr>
                ))}
                {items.length === 0 && (
                  <tr>
                    <td colSpan={5} className="muted" style={{ padding: 14 }}>No feedback found. Add a few entries to populate the dashboard.</td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>

          <div className="card">
            <div className="sectionTitle">Clusters</div>
            <div className="muted" style={{ marginBottom: 10 }}>
              Clusters are computed across stored feedback using TF‑IDF + KMeans. Click “Rebuild clusters” after adding data.
            </div>

            {!clusters || clusters.clusters.length === 0 ? (
              <div className="muted">No clusters to show yet.</div>
            ) : (
              <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fill, minmax(240px, 1fr))", gap: 10 }}>
                {clusters.clusters.map((c) => (
                  <div key={c.clusterId} className="card" style={{ padding: 12 }}>
                    <div style={{ fontWeight: 800, marginBottom: 6 }}>Cluster {c.clusterId} • {c.size} items</div>
                    <div className="badges">
                      {(c.topTerms || []).slice(0, 8).map((t) => <span className="badge" key={t}>{t}</span>)}
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
