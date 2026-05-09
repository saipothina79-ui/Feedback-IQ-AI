package com.feedbackiq.backend.service;

import com.feedbackiq.backend.domain.FeedbackItem;
import com.feedbackiq.backend.ml.MlClient;
import com.feedbackiq.backend.ml.MlClusterRequest;
import com.feedbackiq.backend.ml.MlClusterResponse;
import com.feedbackiq.backend.repo.FeedbackRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ClusterService {

    private final FeedbackRepository repo;
    private final MlClient ml;

    public ClusterService(FeedbackRepository repo, MlClient ml) {
        this.repo = repo;
        this.ml = ml;
    }

    @Transactional
    public MlClusterResponse rebuild(int k) {
        List<FeedbackItem> all = repo.findAll();
        List<String> texts = all.stream().map(FeedbackItem::getText).collect(Collectors.toList());
        if (texts.size() < 2) {
            all.forEach(i -> i.setClusterId(null));
            repo.saveAll(all);
            MlClusterResponse empty = new MlClusterResponse();
            empty.labels = Collections.emptyList();
            empty.clusters = Collections.emptyList();
            return empty;
        }

        MlClusterResponse resp = ml.cluster(new MlClusterRequest(texts, k));
        List<Integer> labels = resp.labels;

        for (int i = 0; i < all.size() && i < labels.size(); i++) {
            all.get(i).setClusterId(labels.get(i));
        }
        repo.saveAll(all);
        return resp;
    }

    public Map<Integer, Long> clusterSizes() {
        return repo.findAll().stream()
                .filter(i -> i.getClusterId() != null)
                .collect(Collectors.groupingBy(FeedbackItem::getClusterId, Collectors.counting()));
    }
}
