package com.tao.orchestrator.openapi.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record TransactionRequest(
		
		@JsonProperty("client_id")
        String clientId,

        @JsonProperty("transaction_id")
        String transactionId,

        @JsonProperty("timestamp")
        String timestamp,

        @JsonProperty("user_id")
        String userId,

        @JsonProperty("card_number")
        String cardNumber,

        @JsonProperty("amount")
        Double amount,

        @JsonProperty("currency")
        String currency,

        @JsonProperty("ip_address")
        String ipAddress,

        @JsonProperty("current_latitude")
        Double currentLatitude,

        @JsonProperty("current_longitude")
        Double currentLongitude,

        @JsonProperty("current_country")
        String currentCountry,

        @JsonProperty("txn_status")
        String txnStatus
) {}
