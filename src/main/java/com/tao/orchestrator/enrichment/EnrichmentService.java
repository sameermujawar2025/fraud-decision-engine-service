package com.tao.orchestrator.enrichment;

import com.tao.orchestrator.openapi.model.TransactionRequest;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;

@Service
public class EnrichmentService {

	public TransactionRequest enrich(TransactionRequest input) {

        // Since record fields are immutable, we simply return a NEW record.
        // No masking, no transformations, just pass-through.

        return new TransactionRequest(
        		input.clientId(),
                input.transactionId(),
                input.timestamp(),
                input.userId(),
                input.cardNumber(),
                input.amount(),
                input.currency(),
                input.transactionType(),
                input.paymentChannel(),
                input.deviceId(),
                input.ipAddress(),
                input.currentLatitude(),
                input.currentLongitude(),
                input.currentCountry(),
                input.txnStatus()  // preserved, may be null
        );
    }
}
