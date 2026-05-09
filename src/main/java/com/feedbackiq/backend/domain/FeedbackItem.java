package com.feedbackiq.backend.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "feedback_items")
public class FeedbackItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 5000)
    private String text;

    @Column(nullable = false, length = 64)
    private String source;

    @Column(length = 64)
    private String productArea;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    // Analysis outputs
    @Column(length = 16)
    private String sentimentLabel;

    private Double sentimentScore;

    private Double urgencyScore;

    @Column(length = 500)
    private String keywordsCsv;

    @Column
    private Integer clusterId;

    public Long getId() { return id; }
    public String getText() { return text; }
    public String getSource() { return source; }
    public String getProductArea() { return productArea; }
    public Instant getCreatedAt() { return createdAt; }
    public String getSentimentLabel() { return sentimentLabel; }
    public Double getSentimentScore() { return sentimentScore; }
    public Double getUrgencyScore() { return urgencyScore; }
    public String getKeywordsCsv() { return keywordsCsv; }
    public Integer getClusterId() { return clusterId; }

    public void setId(Long id) { this.id = id; }
    public void setText(String text) { this.text = text; }
    public void setSource(String source) { this.source = source; }
    public void setProductArea(String productArea) { this.productArea = productArea; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public void setSentimentLabel(String sentimentLabel) { this.sentimentLabel = sentimentLabel; }
    public void setSentimentScore(Double sentimentScore) { this.sentimentScore = sentimentScore; }
    public void setUrgencyScore(Double urgencyScore) { this.urgencyScore = urgencyScore; }
    public void setKeywordsCsv(String keywordsCsv) { this.keywordsCsv = keywordsCsv; }
    public void setClusterId(Integer clusterId) { this.clusterId = clusterId; }
}
