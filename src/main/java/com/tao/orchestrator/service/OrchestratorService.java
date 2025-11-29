package com.tao.orchestrator.service;

import com.tao.orchestrator.client.FeatureClient;
import com.tao.orchestrator.client.MlClient;
import com.tao.orchestrator.client.RuleEngineClient;
import com.tao.orchestrator.config.AppProperties;
import com.tao.orchestrator.dto.OrchestratorResponse;
import com.tao.orchestrator.openapi.model.BlacklistCheckResponse;
import com.tao.orchestrator.openapi.model.FeatureRequest;
import com.tao.orchestrator.openapi.model.FeatureResponse;
import com.tao.orchestrator.openapi.model.MlResponse;
import com.tao.orchestrator.openapi.model.MlResponse.ModelScores;
import com.tao.orchestrator.openapi.model.RuleEvaluationResponse;
import com.tao.orchestrator.openapi.model.RuleEvaluationResponse.RuleHit;
import com.tao.orchestrator.openapi.model.TransactionRequest;

import java.util.Collections;

import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class OrchestratorService {
	
	private static final Logger log = LoggerFactory.getLogger(OrchestratorService.class);


	private final FeatureClient featureClient;
    private final RuleEngineClient ruleClient;
    private final MlClient mlClient;
    private final AppProperties props;

    public OrchestratorService(
            FeatureClient featureClient,
            RuleEngineClient ruleClient,
            MlClient mlClient,
            AppProperties props
    ) {
        this.featureClient = featureClient;
        this.ruleClient = ruleClient;
        this.mlClient = mlClient;
        this.props = props;
    }

    /**
     * Main pipeline:
     * 1. Call feature-service
     * 2. In parallel: rule-engine + ML-service
     * 3. Merge final score + decision
     */
    public Mono<OrchestratorResponse> evaluate(TransactionRequest tx) {
    	log.info("➡️ Received Transaction for Evaluation: {}", tx.transactionId());
    	
    	 log.info("➡️ Received Transaction for Evaluation: {}", tx.transactionId());

         // ----------- 🔥 STEP 1 — BLACKLIST PRE-CHECK ------------
         return featureClient.checkBlacklist(tx.userId(), tx.cardNumber(), tx.ipAddress())
                 .doOnNext(resp -> log.info("BlacklistCheck → {}", resp))
                 .onErrorResume(e -> {
                     log.warn("⚠️ Blacklist check failed, continuing normal flow: {}", e.getMessage());
                     return Mono.just(new BlacklistCheckResponse(false, Collections.emptyList()));
                 })
                 .flatMap(bl -> {

                     // If blacklisted → STOP pipeline + return BLOCK
                     if (bl.is_blacklisted()) {
                         log.warn("⛔ BLOCKED by Blacklist Pre-Check for {}", tx.transactionId());

                         return Mono.just(
                                 new OrchestratorResponse(
                                         tx.transactionId(),
                                         null,            // no features
                                         null,            // no rules
                                         null,            // no ML
                                         100.0,           // hard block score
                                         "BLOCK"          // final decision
                                 )
                         );
                     }

                     // ---------- NOT blacklisted → continue normal flow -----------

                     FeatureRequest fReq = new FeatureRequest(
                             tx.transactionId(),
                             tx.timestamp(),
                             tx.userId(),
                             tx.cardNumber(),
                             tx.amount(),
                             tx.currency(),
                             tx.ipAddress(),
                             tx.currentLatitude(),
                             tx.currentLongitude(),
                             tx.currentCountry()
                     );

                     return featureClient.compute(fReq)
                             .doOnNext(fr -> log.info("FeatureResponse Received → {}", fr))
                             .flatMap(fr -> {

                                 Mono<RuleEvaluationResponse> ruleMono =
                                         ruleClient.evaluate(tx, fr)
                                                 .onErrorResume(e -> Mono.just(defaultRuleResponse(tx)));

                                 Mono<MlResponse> mlMono =
                                         mlClient.predict(tx, fr)
                                                 .onErrorResume(e -> Mono.just(defaultMlResponse(tx)));

                                 return Mono.zip(ruleMono, mlMono)
                                         .map(tuple -> merge(tx, fr, tuple.getT1(), tuple.getT2()));
                             });
                 });
     }

    /** Default Rule Response if rule-engine fails */
    private RuleEvaluationResponse defaultRuleResponse(TransactionRequest tx) {
    	log.warn("Using Default Rule Response for {}", tx.transactionId());
        return new RuleEvaluationResponse(
                tx.clientId(),
                tx.transactionId(),
                0,
                "APPROVE",
                Collections.<RuleHit>emptyList()
        );
    }

    /** Default ML Response if ml-service fails */
    private MlResponse defaultMlResponse(TransactionRequest tx) {
    	log.warn("Using Default ML Response for {}", tx.transactionId());
        ModelScores scores = new ModelScores(0.0, 0.0, 0.0);
        return new MlResponse(
                tx.transactionId(),
                scores,
                0.0
        );
    }

    /**
     * Merge feature + rule + ml response → final decision
     */
    private OrchestratorResponse merge(
            TransactionRequest tx,
            FeatureResponse fr,
            RuleEvaluationResponse rr,
            MlResponse ml
    ) {

        double ruleScore = rr.totalScore() == null ? 0 : rr.totalScore();
        double mlScore = ml.ensembleScore() == null ? 0 : ml.ensembleScore();

        // Weighted combination
        double combined =
                props.getWeighting().getRuleWeight() * ruleScore +
                props.getWeighting().getMlWeight() * mlScore;

        // Decision thresholds
        String decision =
                combined >= props.getThresholds().getBlock() ? "BLOCK" :
                combined >= props.getThresholds().getChallenge() ? "CHALLENGE" :
                "APPROVE";

        log.info("Final Decision for {} → {}, combinedScore={}", tx.transactionId(), decision, combined);
        return new OrchestratorResponse(
                tx.transactionId(),
                fr,
                rr,
                ml,
                combined,
                decision
        );
    }
}