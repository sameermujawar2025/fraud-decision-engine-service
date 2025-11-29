package com.tao.orchestrator.openapi.model;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record BlacklistCheckResponse(
		
		boolean is_blacklisted,
		
        List<Map<String, Object>> matches
		) {

}
