package com.feedbackiq.backend.api;

import com.feedbackiq.backend.api.dto.CreateFeedbackRequest;
import com.feedbackiq.backend.api.dto.FeedbackResponse;
import com.feedbackiq.backend.api.dto.StatsResponse;
import com.feedbackiq.backend.domain.FeedbackItem;
import com.feedbackiq.backend.repo.FeedbackRepository;
import com.feedbackiq.backend.service.FeedbackService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class FeedbackController {

    private final FeedbackService service;
    private final FeedbackRepository repo;

    public FeedbackController(FeedbackService service, FeedbackRepository repo) {
        this.service = service;
        this.repo = repo;
    }

    @PostMapping("/feedback")
    public FeedbackResponse create(@Valid @RequestBody CreateFeedbackRequest req) {
        FeedbackItem saved = service.create(req);
        return toResponse(saved);
    }

    @GetMapping("/feedback")
    public List<FeedbackResponse> list(
            @RequestParam Optional<String> q,
            @RequestParam Optional<String> sentiment,
            @RequestParam Optional<Double> minUrgency
    ) {
        List<FeedbackItem> all = repo.findAll();
        return all.stream()
                .filter(i -> q.map(s -> {
                    String text = i.getText() == null ? "" : i.getText();
                    return text.toLowerCase().contains(s.toLowerCase());
                }).orElse(true))
                .filter(i -> sentiment.map(s -> {
                    String label = i.getSentimentLabel();
                    return label != null && s.equalsIgnoreCase(label);
                }).orElse(true))
                .filter(i -> minUrgency.map(m ->
                        i.getUrgencyScore() != null && i.getUrgencyScore() >= m
                ).orElse(true))
                .sorted(Comparator.comparing(FeedbackItem::getCreatedAt).reversed())
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @GetMapping("/stats")
    public StatsResponse stats() {
        List<FeedbackItem> all = repo.findAll();

        Map<String, Long> sentimentCounts = all.stream()
                .collect(Collectors.groupingBy(
                        i -> Optional.ofNullable(i.getSentimentLabel()).orElse("unknown"),
                        Collectors.counting()
                ));

        Map<String, Long> urgencyBands = new LinkedHashMap<String, Long>();
        urgencyBands.put("low (0-0.33)", 0L);
        urgencyBands.put("medium (0.34-0.66)", 0L);
        urgencyBands.put("high (0.67-1)", 0L);

        for (FeedbackItem i : all) {
            double u = (i.getUrgencyScore() == null) ? 0.0 : i.getUrgencyScore();
            if (u <= 0.33) {
                urgencyBands.put("low (0-0.33)", urgencyBands.get("low (0-0.33)") + 1);
            } else if (u <= 0.66) {
                urgencyBands.put("medium (0.34-0.66)", urgencyBands.get("medium (0.34-0.66)") + 1);
            } else {
                urgencyBands.put("high (0.67-1)", urgencyBands.get("high (0.67-1)") + 1);
            }
        }

        StatsResponse resp = new StatsResponse();
        resp.sentimentCounts = sentimentCounts;
        resp.urgencyBands = urgencyBands;
        return resp;
    }

    private FeedbackResponse toResponse(FeedbackItem item) {
        FeedbackResponse r = new FeedbackResponse();
        r.id = item.getId();
        r.text = item.getText();
        r.source = item.getSource();
        r.productArea = item.getProductArea();
        r.createdAt = item.getCreatedAt();
        r.sentimentLabel = item.getSentimentLabel();
        r.sentimentScore = item.getSentimentScore();
        r.urgencyScore = item.getUrgencyScore();
        r.clusterId = item.getClusterId();

        String csv = item.getKeywordsCsv();
        if (csv == null || csv.trim().isEmpty()) {
            r.keywords = Collections.emptyList();
        } else {
            r.keywords = Arrays.stream(csv.split(","))
                    .map(String::trim)
                    .filter(s -> s != null && !s.trim().isEmpty())
                    .collect(Collectors.toList());
        }

        return r;
    }
}
