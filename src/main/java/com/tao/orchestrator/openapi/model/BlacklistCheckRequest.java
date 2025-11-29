package com.tao.orchestrator.openapi.model;

public record BlacklistCheckRequest(

		String user_id, String card_number, String ip_address

) {

}
