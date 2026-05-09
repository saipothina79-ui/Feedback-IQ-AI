package com.feedbackiq.backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app")
public class AppProperties {
    private String mlBaseUrl = "http://localhost:8000";

    public String getMlBaseUrl() {
        return mlBaseUrl;
    }

    public void setMlBaseUrl(String mlBaseUrl) {
        this.mlBaseUrl = mlBaseUrl;
    }
}
