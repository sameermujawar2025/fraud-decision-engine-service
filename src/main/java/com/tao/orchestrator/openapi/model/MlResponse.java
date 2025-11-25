package com.tao.orchestrator.openapi.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record MlResponse(
		
		 	@JsonProperty("transaction_id")
	        String transactionId,

	        @JsonProperty("model_scores")
	        ModelScores modelScores,

	        @JsonProperty("ensemble_score")
	        Double ensembleScore
		
		) {
	
	public record ModelScores(

            @JsonProperty("xgboost_score")
            Double xgboostScore,

            @JsonProperty("autoencoder_score")
            Double autoencoderScore,

            @JsonProperty("isolation_forest_score")
            Double isolationForestScore
    ) {}
	
}
