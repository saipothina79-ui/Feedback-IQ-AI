package com.feedbackiq.backend.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateFeedbackRequest {

    @NotBlank
    @Size(min = 3, max = 5000)
    private String text;

    @NotBlank
    @Size(min = 2, max = 64)
    private String source;

    @Size(max = 64)
    private String productArea;

    public String getText() { return text; }
    public String getSource() { return source; }
    public String getProductArea() { return productArea; }

    public void setText(String text) { this.text = text; }
    public void setSource(String source) { this.source = source; }
    public void setProductArea(String productArea) { this.productArea = productArea; }
}
