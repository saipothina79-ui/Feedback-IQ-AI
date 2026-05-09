package com.feedbackiq.backend.api.dto;

import java.util.List;

public class ClusterResponse {
    public List<ClusterItem> clusters;

    public static class ClusterItem {
        public Integer clusterId;
        public Integer size;
        public List<String> topTerms;
    }
}
