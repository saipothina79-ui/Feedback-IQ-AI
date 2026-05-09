package com.feedbackiq.backend.ml;

import java.util.List;

public class MlAnalyzeResponse {
    public double sentiment_score;
    public String sentiment_label;
    public double urgency_score;
    public List<String> keywords;
}
