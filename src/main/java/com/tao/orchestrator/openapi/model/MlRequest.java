package com.tao.orchestrator.openapi.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record MlRequest(
		
		@JsonProperty("transaction_id") String transactionId,
        @JsonProperty("user_id") String userId,
        @JsonProperty("card_number") String cardNumber,
        @JsonProperty("features") MlFeatureVector features
		
		) {
   
}
