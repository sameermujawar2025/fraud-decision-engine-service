package com.tao.orchestrator.openapi.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.tao.orchestrator.dto.RuleFeatureDto;

public record RuleEvaluationRequest(
		
		@JsonProperty("clientId")
        String clientId,

        @JsonProperty("transaction_id")
        String transactionId,

        @JsonProperty("features")
        RuleFeatureDto features
	        
		
		) {
    
}
