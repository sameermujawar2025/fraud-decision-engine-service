package com.tao.orchestrator.openapi.model;

import java.math.BigDecimal;
import com.fasterxml.jackson.annotation.JsonProperty;

public record RuleConfigResponse (

        @JsonProperty("clientId")
        String clientId,

        @JsonProperty("ruleWeight")
        BigDecimal ruleWeight,

        @JsonProperty("mlWeight")
        BigDecimal mlWeight,

        @JsonProperty("blockThreshold")
        Integer blockThreshold,

        @JsonProperty("challengeThreshold")
        Integer challengeThreshold
) {}
