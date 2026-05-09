export type FeedbackItem = {
  id: number;
  text: string;
  source: string;
  productArea?: string | null;
  createdAt: string;
  sentimentLabel?: string | null;
  sentimentScore?: number | null;
  urgencyScore?: number | null;
  keywords: string[];
  clusterId?: number | null;
};

export type Stats = {
  sentimentCounts: Record<string, number>;
  urgencyBands: Record<string, number>;
};

export type ClusterItem = {
  clusterId: number;
  size: number;
  topTerms: string[];
};

export type ClusterResponse = {
  clusters: ClusterItem[];
};

const base = (import.meta as any).env?.VITE_API_BASE || "";

async function http<T>(path: string, init?: RequestInit): Promise<T> {
  const res = await fetch(base + path, {
    headers: { "Content-Type": "application/json" },
    ...init,
  });
  if (!res.ok) {
    const text = await res.text();
    throw new Error(text || `Request failed: ${res.status}`);
  }
  return (await res.json()) as T;
}

export async function createFeedback(payload: { text: string; source: string; productArea?: string }): Promise<FeedbackItem> {
  return http<FeedbackItem>("/api/feedback", { method: "POST", body: JSON.stringify(payload) });
}

export async function listFeedback(params: { q?: string; sentiment?: string; minUrgency?: number } = {}): Promise<FeedbackItem[]> {
  const usp = new URLSearchParams();
  if (params.q) usp.set("q", params.q);
  if (params.sentiment) usp.set("sentiment", params.sentiment);
  if (typeof params.minUrgency === "number") usp.set("minUrgency", String(params.minUrgency));
  const qs = usp.toString();
  return http<FeedbackItem[]>(`/api/feedback${qs ? "?" + qs : ""}`);
}

export async function getStats(): Promise<Stats> {
  return http<Stats>("/api/stats");
}

export async function rebuildClusters(k = 6): Promise<ClusterResponse> {
  return http<ClusterResponse>(`/api/clusters/rebuild?k=${k}`, { method: "POST" });
}
