package com.feedbackiq.backend.service;

import com.feedbackiq.backend.api.dto.CreateFeedbackRequest;
import com.feedbackiq.backend.domain.FeedbackItem;
import com.feedbackiq.backend.ml.MlAnalyzeResponse;
import com.feedbackiq.backend.ml.MlClient;
import com.feedbackiq.backend.repo.FeedbackRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.StringJoiner;

@Service
public class FeedbackService {

    private final FeedbackRepository repo;
    private final MlClient ml;

    public FeedbackService(FeedbackRepository repo, MlClient ml) {
        this.repo = repo;
        this.ml = ml;
    }

    @Transactional
    public FeedbackItem create(CreateFeedbackRequest req) {
        FeedbackItem item = new FeedbackItem();
        item.setText(req.getText());
        item.setSource(req.getSource());
        item.setProductArea(req.getProductArea());

        MlAnalyzeResponse analysis = ml.analyze(req.getText());
        item.setSentimentLabel(analysis.sentiment_label);
        item.setSentimentScore(analysis.sentiment_score);
        item.setUrgencyScore(analysis.urgency_score);

        StringJoiner joiner = new StringJoiner(",");
        if (analysis.keywords != null) {
            for (String k : analysis.keywords) {
                joiner.add(k);
            }
        }
        item.setKeywordsCsv(joiner.toString());

        return repo.save(item);
    }
}
