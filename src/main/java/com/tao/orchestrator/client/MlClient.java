package com.tao.orchestrator.client;

import com.tao.orchestrator.config.AppProperties;
import com.tao.orchestrator.openapi.model.FeatureResponse;
import com.tao.orchestrator.openapi.model.MlFeatureVector;
import com.tao.orchestrator.openapi.model.MlRequest;
import com.tao.orchestrator.openapi.model.MlResponse;
import com.tao.orchestrator.openapi.model.TransactionRequest;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Component
public class MlClient {

    private final WebClient webClient;
    private final AppProperties props;

    public MlClient(@Qualifier("pythonWebClient")WebClient webClient, AppProperties props) {
        this.webClient = webClient;
        this.props = props;
    }

    public Mono<MlResponse> predict(TransactionRequest tx, FeatureResponse fr) {

        MlFeatureVector fv = new MlFeatureVector(
                fr.features().txnCountLast10min(),
                fr.features().uniqueCardsOnIp(),
                fr.features().declineRatioLast10min(),
                fr.features().distanceFromLastLocationKm(),
                fr.features().speedKmph(),
                fr.features().amountZscore(),
                fr.features().countryChangeFlag(),
                fr.features().hourOfDay(),
                fr.features().highValueFlag(),
                fr.features().blacklistFlag() == null ? false : fr.features().blacklistFlag()
        );

        MlRequest req = new MlRequest(
                tx.transactionId(),
                tx.userId(),
                tx.cardNumber(),
                fv
        );

        return webClient.post()
                .uri(props.getMlService().getUrl())
                .bodyValue(req)
                .retrieve()
                .bodyToMono(MlResponse.class)
                .timeout(Duration.ofMillis(props.getMlService().getTimeoutMillis()));
    }
}
