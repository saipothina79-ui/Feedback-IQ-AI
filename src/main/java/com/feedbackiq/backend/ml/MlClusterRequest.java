package com.feedbackiq.backend.ml;

import java.util.List;

public class MlClusterRequest {
    public List<String> texts;
    public int k;

    public MlClusterRequest(List<String> texts, int k) {
        this.texts = texts;
        this.k = k;
    }
}
