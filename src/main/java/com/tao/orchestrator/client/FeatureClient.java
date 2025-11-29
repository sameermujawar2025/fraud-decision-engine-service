package com.tao.orchestrator.client;

import com.tao.orchestrator.config.AppProperties;
import com.tao.orchestrator.openapi.model.BlacklistCheckRequest;
import com.tao.orchestrator.openapi.model.BlacklistCheckResponse;
import com.tao.orchestrator.openapi.model.FeatureRequest;
import com.tao.orchestrator.openapi.model.FeatureResponse;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Component
public class FeatureClient {

    private final WebClient webClient;
    private final AppProperties props;

    public FeatureClient(@Qualifier("pythonWebClient")WebClient webClient, AppProperties props) {
        this.webClient = webClient;
        this.props = props;
    }

    public Mono<FeatureResponse> compute(FeatureRequest fr) {
        return webClient.post()
                .uri(props.getFeatureService().getUrl())
                .bodyValue(fr)  // now snake_case via record
                .retrieve()
                .bodyToMono(FeatureResponse.class)
                .timeout(Duration.ofMillis(props.getFeatureService().getTimeoutMillis()));
    }
    
    public Mono<BlacklistCheckResponse> checkBlacklist(String userId, String card, String ip) {
        BlacklistCheckRequest req = new BlacklistCheckRequest(userId, card, ip);

        return webClient.post()
                .uri(props.getFeatureService().getBlacklistUrl())
                .bodyValue(req)
                .retrieve()
                .bodyToMono(BlacklistCheckResponse.class)
                .timeout(Duration.ofMillis(props.getFeatureService().getTimeoutMillis()));
    }

}
