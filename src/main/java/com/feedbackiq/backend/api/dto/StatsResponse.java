package com.feedbackiq.backend.api.dto;

import java.util.Map;

public class StatsResponse {
    public Map<String, Long> sentimentCounts;
    public Map<String, Long> urgencyBands;
}
