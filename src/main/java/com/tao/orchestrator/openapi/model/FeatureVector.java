package com.tao.orchestrator.openapi.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public record FeatureVector(
		
		@JsonProperty("txn_count_last_10min")
        Integer txnCountLast10min,

        @JsonProperty("unique_cards_on_ip")
        Integer uniqueCardsOnIp,

        @JsonProperty("decline_ratio_last_10min")
        Double declineRatioLast10min,

        @JsonProperty("distance_from_last_location_km")
        Double distanceFromLastLocationKm,

        @JsonProperty("speed_kmph")
        Double speedKmph,

        @JsonProperty("amount_zscore")
        Double amountZscore,

        @JsonProperty("country_change_flag")
        Boolean countryChangeFlag,

        @JsonProperty("hour_of_day")
        Integer hourOfDay,

        @JsonProperty("high_value_flag")
        Boolean highValueFlag,

        @JsonProperty("blacklist_flag")
        Boolean blacklistFlag,

        @JsonProperty("blacklist_matches")
        List<BlacklistMatch> blacklistMatches
		
		) {
    
}
