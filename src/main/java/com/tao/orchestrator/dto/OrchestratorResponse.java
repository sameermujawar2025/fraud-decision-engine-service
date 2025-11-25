package com.tao.orchestrator.dto;

import com.tao.orchestrator.openapi.model.RuleEvaluationResponse;
import com.tao.orchestrator.openapi.model.MlResponse;
import com.tao.orchestrator.openapi.model.FeatureResponse;

public record OrchestratorResponse(
		
		String transactionId,
        FeatureResponse features,
        RuleEvaluationResponse ruleResponse,
        MlResponse mlResponse,
        double combinedScore,
        String decision
		
		) {

}
