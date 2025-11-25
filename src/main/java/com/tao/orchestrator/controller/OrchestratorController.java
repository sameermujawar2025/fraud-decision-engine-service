package com.tao.orchestrator.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tao.orchestrator.service.OrchestratorService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.tao.orchestrator.openapi.model.TransactionRequest;
import com.tao.orchestrator.enrichment.EnrichmentService;

import reactor.core.publisher.Mono;

@Tag(name = "Orchestrator", description = "Orchestrator for feature → rules → ML pipeline")
@RestController
@RequestMapping("/api/v1/transactions")
public class OrchestratorController {

	private final EnrichmentService enrichmentService;
	private final OrchestratorService orchestratorService;

	public OrchestratorController(EnrichmentService enrichmentService, OrchestratorService orchestratorService) {

		this.enrichmentService = enrichmentService;
		this.orchestratorService = orchestratorService;
	}

	@Operation(summary = "Evaluate transaction", description = "Enriches transaction and calls: feature-service → rule-engine → ml-service.")
	@PostMapping("/evaluate")
	public Mono<ResponseEntity<?>> evaluate(@RequestBody TransactionRequest req) {
		TransactionRequest enriched = enrichmentService.enrich(req);
		return orchestratorService.evaluate(enriched).map(ResponseEntity::ok);
	}
}
