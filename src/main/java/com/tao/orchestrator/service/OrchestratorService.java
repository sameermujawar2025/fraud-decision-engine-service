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
import com.tao.orchestrator.openapi.model.RuleConfigResponse;
import com.tao.orchestrator.openapi.model.RuleEvaluationResponse;
import com.tao.orchestrator.openapi.model.RuleEvaluationResponse.RuleHit;
import com.tao.orchestrator.openapi.model.TransactionRequest;

import java.math.BigDecimal;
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
 // =============================================================
    // 🚀 MAIN ORCHESTRATION PIPELINE
    // =============================================================
    public Mono<OrchestratorResponse> evaluate(TransactionRequest tx) {

        log.info("➡️ Received Transaction for Evaluation: {}", tx.transactionId());

        // ----------- 1️⃣ FETCH RULE CONFIG DYNAMICALLY -------------
        Mono<RuleConfigResponse> cfgMono =
                ruleClient.getConfig(tx.clientId())
                        .doOnNext(cfg -> log.info("RuleConfig Received → {}", cfg))
                        .onErrorResume(e -> {
                            log.warn("⚠️ RuleConfig API FAILED → Using defaults {}", e.getMessage());
                            return Mono.just(defaultConfig(tx.clientId()));
                        });

        // ----------- 2️⃣ BLACKLIST PRE-CHECK -----------------------
        Mono<BlacklistCheckResponse> blacklistMono =
                featureClient.checkBlacklist(tx.userId(), tx.cardNumber(), tx.ipAddress())
                        .doOnNext(r -> log.info("BlacklistCheck → {}", r))
                        .onErrorResume(e -> {
                            log.warn("⚠️ Blacklist API FAILED → Skipping blacklist {}", e.getMessage());
                            return Mono.just(new BlacklistCheckResponse(false, Collections.emptyList()));
                        });

        return Mono.zip(cfgMono, blacklistMono)
                .flatMap(tuple -> {

                    RuleConfigResponse cfg = tuple.getT1();
                    BlacklistCheckResponse bl = tuple.getT2();

                    // HARD BLOCK
                    if (bl.is_blacklisted()) {
                        log.warn("⛔ HARD BLOCKED by Blacklist Pre-Check for {}", tx.transactionId());
                        return Mono.just(new OrchestratorResponse(
                                tx.transactionId(),
                                null,
                                null,
                                null,
                                100.0,
                                "BLOCK"
                        ));
                    }

                    // ----------- 3️⃣ FEATURE SERVICE -----------------------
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
                            .doOnNext(fr -> log.info("FeatureResponse → {}", fr))
                            .flatMap(fr -> runRulesAndMl(tx, fr, cfg));
                });
    }

    // =============================================================
    // 🚀 PARALLEL RULE ENGINE + ML EXECUTION
    // =============================================================
    private Mono<OrchestratorResponse> runRulesAndMl(
            TransactionRequest tx,
            FeatureResponse fr,
            RuleConfigResponse cfg
    ) {

        Mono<RuleEvaluationResponse> ruleMono =
                ruleClient.evaluate(tx, fr)
                .onErrorResume(e -> {
                    log.error("RuleEngine failed → {}", e.getMessage());
                    return Mono.just(defaultRuleResponse(tx));
                });

        Mono<MlResponse> mlMono =
                mlClient.predict(tx, fr)
                .onErrorResume(e -> {
                    log.error("ML failed → {}", e.getMessage());
                    return Mono.just(defaultMlResponse(tx));
                });

        return Mono.zip(ruleMono, mlMono)
                .map(tuple -> merge(tx, fr, tuple.getT1(), tuple.getT2(), cfg));
    }

    // =============================================================
    // 🚀 DEFAULT RESPONSES (FAIL-SAFE)
    // =============================================================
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

    private MlResponse defaultMlResponse(TransactionRequest tx) {
        log.warn("Using Default ML Response for {}", tx.transactionId());
        ModelScores scores = new MlResponse.ModelScores(0.0, 0.0, 0.0);
        return new MlResponse(tx.transactionId(), scores, 0.0);
    }

    // =============================================================
    // 🚀 DYNAMIC MERGE LOGIC WITH RUNTIME RULE CONFIG
    // =============================================================
    private OrchestratorResponse merge(
            TransactionRequest tx,
            FeatureResponse fr,
            RuleEvaluationResponse rr,
            MlResponse ml,
            RuleConfigResponse cfg
    ) {

        double ruleScore = rr.totalScore() == null ? 0 : rr.totalScore();
        double mlScore = ml.ensembleScore() == null ? 0 : ml.ensembleScore();

        double combined =
                cfg.ruleWeight().doubleValue() * ruleScore +
                cfg.mlWeight().doubleValue() * mlScore;

        String decision =
                combined >= cfg.blockThreshold() ? "BLOCK" :
                combined >= cfg.challengeThreshold() ? "CHALLENGE" :
                "APPROVE";

        log.info("🎯 FINAL DECISION for {} → {} (score={})",
                tx.transactionId(), decision, combined);

        return new OrchestratorResponse(
                tx.transactionId(),
                fr,
                rr,
                ml,
                combined,
                decision
        );
    }

    // =============================================================
    // 🚀 FALLBACK CONFIG WHEN RULE-CONFIG API FAILS
    // =============================================================
    private RuleConfigResponse defaultConfig(String clientId) {
        return new RuleConfigResponse(
                clientId,
                BigDecimal.valueOf(props.getWeighting().getRuleWeight()),
                BigDecimal.valueOf(props.getWeighting().getMlWeight()),
                props.getThresholds().getBlock(),
                props.getThresholds().getChallenge()
        );
    }
}