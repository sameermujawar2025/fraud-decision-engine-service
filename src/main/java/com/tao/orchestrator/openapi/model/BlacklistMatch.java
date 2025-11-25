package com.tao.orchestrator.openapi.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record BlacklistMatch(
		
		@JsonProperty("user_id") String userId,
        @JsonProperty("card_number") String cardNumber,
        @JsonProperty("ip_address") String ipAddress,
        @JsonProperty("reason") String reason,
        @JsonProperty("source") String source
        
		) {

}
