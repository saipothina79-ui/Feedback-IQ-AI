package com.feedbackiq.backend.ml;

import java.util.List;

public class MlClusterResponse {
    public List<Integer> labels;
    public List<ClusterItem> clusters;

    public static class ClusterItem {
        public int cluster_id;
        public int size;
        public List<String> top_terms;
    }
}
