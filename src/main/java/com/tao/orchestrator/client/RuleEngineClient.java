package com.tao.orchestrator.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tao.orchestrator.config.AppProperties;
import com.tao.orchestrator.dto.RuleFeatureDto;
import com.tao.orchestrator.openapi.model.FeatureResponse;
import com.tao.orchestrator.openapi.model.FeatureVector;
import com.tao.orchestrator.openapi.model.RuleConfigResponse;
import com.tao.orchestrator.openapi.model.RuleEvaluationRequest;
import com.tao.orchestrator.openapi.model.RuleEvaluationResponse;
import com.tao.orchestrator.openapi.model.TransactionRequest;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Component
public class RuleEngineClient {

	 private final WebClient ruleClient;
	    private final AppProperties props;

	    public RuleEngineClient(
	            @Qualifier("ruleEngineWebClient") WebClient ruleClient,
	            AppProperties props
	    ) {
	        this.ruleClient = ruleClient;
	        this.props = props;
	    }

    public Mono<RuleEvaluationResponse> evaluate(TransactionRequest tx, FeatureResponse fr) {

        FeatureVector f = fr.features();

        RuleFeatureDto dto = new RuleFeatureDto(
                fr.features().txnCountLast10min(),
                fr.features().uniqueCardsOnIp(),
                fr.features().declineRatioLast10min(),
                fr.features().distanceFromLastLocationKm(),
                fr.features().speedKmph(),
                fr.features().amountZscore(),
                fr.features().countryChangeFlag(),
                fr.features().hourOfDay(),
                fr.features().highValueFlag(),
                fr.features().blacklistFlag()
        );

        RuleEvaluationRequest req = new RuleEvaluationRequest(
                tx.clientId(),            // clientId
                tx.transactionId(),     // transactionId
                dto            // camelCase features
        );
        
        try {
			System.out.println("RULE-ENGINE REQUEST: " + new ObjectMapper().writeValueAsString(req));
		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}


        return ruleClient.post()
                .uri(props.getRuleEngine().getUrl())
                .bodyValue(req)
                .retrieve()
                .bodyToMono(RuleEvaluationResponse.class);
    }
    
    public Mono<RuleConfigResponse> getConfig(String clientId) {
        String url = props.getRuleEngine().getConfigUrl() + "/" + clientId;

        return ruleClient.get()
                .uri(url)
                .retrieve()
                .bodyToMono(RuleConfigResponse.class)
                .timeout(Duration.ofMillis(props.getRuleEngine().getTimeoutMillis()));
    }
}