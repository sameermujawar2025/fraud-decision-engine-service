package com.tao.orchestrator.dto;

import com.tao.orchestrator.openapi.model.RuleEvaluationResponse;
import com.tao.orchestrator.openapi.model.MlResponse;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.tao.orchestrator.openapi.model.FeatureResponse;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record OrchestratorResponse(
		
		String transactionId,
		@JsonIgnore
        FeatureResponse features,
        RuleEvaluationResponse ruleResponse,
        MlResponse mlResponse,
        double combinedScore,
        String decision
		
		) {

}
