package com.tao.orchestrator.openapi.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RuleEvaluationResponse(

		@JsonProperty("clientId") String clientId,

		@JsonProperty("transactionId") String transactionId,

		@JsonProperty("totalScore") Integer totalScore,

		@JsonProperty("decision") String decision,

		@JsonProperty("hits") List<RuleHit> hits) {

	public record RuleHit(@JsonProperty("ruleCode") String ruleCode, @JsonProperty("ruleName") String ruleName,
			@JsonProperty("riskPoints") Integer riskPoints, @JsonProperty("reason") String reason) {
	}
}
