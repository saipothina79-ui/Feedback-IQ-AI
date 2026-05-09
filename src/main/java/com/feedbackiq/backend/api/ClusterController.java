package com.feedbackiq.backend.api;

import com.feedbackiq.backend.api.dto.ClusterResponse;
import com.feedbackiq.backend.ml.MlClusterResponse;
import com.feedbackiq.backend.service.ClusterService;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Collections;

@RestController
@RequestMapping("/api/clusters")
@CrossOrigin(origins = "*")
public class ClusterController {

    private final ClusterService clusters;

    public ClusterController(ClusterService clusters) {
        this.clusters = clusters;
    }

    @PostMapping("/rebuild")
    public ClusterResponse rebuild(@RequestParam(defaultValue = "6") int k) {
        MlClusterResponse resp = clusters.rebuild(k);

        ClusterResponse out = new ClusterResponse();
        out.clusters = new ArrayList<>();

        if (resp.clusters != null) {
            for (MlClusterResponse.ClusterItem c : resp.clusters) {
                ClusterResponse.ClusterItem item = new ClusterResponse.ClusterItem();
                item.clusterId = c.cluster_id;
                item.size = c.size;
                item.topTerms = c.top_terms;
                out.clusters.add(item);
            }
        }
        return out;
    }

    @GetMapping
    public ClusterResponse getCurrent() {
        // Current clusters come from last rebuild; front-end uses rebuild to refresh.
        ClusterResponse out = new ClusterResponse();
        out.clusters = Collections.emptyList();
        return out;
    }
}
