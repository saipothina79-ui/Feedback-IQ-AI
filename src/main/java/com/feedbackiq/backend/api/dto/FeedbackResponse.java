package com.feedbackiq.backend.api.dto;

import java.time.Instant;
import java.util.List;

public class FeedbackResponse {
    public Long id;
    public String text;
    public String source;
    public String productArea;
    public Instant createdAt;

    public String sentimentLabel;
    public Double sentimentScore;
    public Double urgencyScore;
    public List<String> keywords;

    public Integer clusterId;
}
