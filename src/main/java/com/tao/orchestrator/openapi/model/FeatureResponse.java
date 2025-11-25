package com.tao.orchestrator.openapi.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record FeatureResponse(

		@JsonProperty("features") FeatureVector features) {

}
