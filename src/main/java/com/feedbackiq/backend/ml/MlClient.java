package com.feedbackiq.backend.ml;

import com.feedbackiq.backend.config.AppProperties;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class MlClient {

    private final RestClient restClient;
    private final AppProperties props;

    public MlClient(RestClient.Builder builder, AppProperties props) {
        this.restClient = builder.build();
        this.props = props;
    }

    public MlAnalyzeResponse analyze(String text) {
        return restClient.post()
                .uri(props.getMlBaseUrl() + "/analyze")
                .body(new AnalyzeReq(text))
                .retrieve()
                .body(MlAnalyzeResponse.class);
    }

    public MlClusterResponse cluster(MlClusterRequest req) {
        return restClient.post()
                .uri(props.getMlBaseUrl() + "/cluster")
                .body(req)
                .retrieve()
                .body(MlClusterResponse.class);
    }

    /**
     * Plain POJO request wrapper (record removed for broader compiler compatibility).
     */
    private static final class AnalyzeReq {
        private final String text;

        private AnalyzeReq(String text) {
            this.text = text;
        }

        public String getText() {
            return text;
        }
    }
}
