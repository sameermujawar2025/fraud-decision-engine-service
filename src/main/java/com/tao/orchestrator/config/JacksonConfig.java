package com.tao.orchestrator.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.module.paramnames.ParameterNamesModule;
import org.springframework.http.MediaType;
import org.springframework.http.codec.json.Jackson2JsonEncoder;
import org.springframework.http.codec.json.Jackson2JsonDecoder;


@Configuration
public class JacksonConfig {
	
	 // ------------------------------
    // 1️⃣ PYTHON SNAKE_CASE MAPPER
    // ------------------------------
    @Bean("snakeCaseMapper")
    @Primary
    public ObjectMapper snakeCaseMapper() {
        return JsonMapper.builder()
                .addModule(new ParameterNamesModule())
                .addModule(new Jdk8Module())
                .addModule(new JavaTimeModule())
                .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
                .build();
    }

    // ---------------------------------------
    // 2️⃣ PYTHON SERVICES WEBCLIENT (DEFAULT)
    // ---------------------------------------
    @Bean("pythonWebClient")
    public WebClient pythonWebClient(@Qualifier("snakeCaseMapper") ObjectMapper mapper) {
        return WebClient.builder()
                .codecs(c -> {
                    c.defaultCodecs().jackson2JsonEncoder(
                            new Jackson2JsonEncoder(mapper, MediaType.APPLICATION_JSON));
                    c.defaultCodecs().jackson2JsonDecoder(
                            new Jackson2JsonDecoder(mapper, MediaType.APPLICATION_JSON));
                })
                .build();
    }

    // -------------------------------------------
    // 3️⃣ RULE-ENGINE WEBCLIENT (CAMEL CASE JSON)
    // -------------------------------------------
    @Bean("ruleEngineWebClient")
    public WebClient ruleEngineWebClient(@Qualifier("snakeCaseMapper") ObjectMapper mapper) {

        return WebClient.builder()
                .codecs(c -> {
                    c.defaultCodecs().jackson2JsonEncoder(
                            new Jackson2JsonEncoder(mapper, MediaType.APPLICATION_JSON));
                    c.defaultCodecs().jackson2JsonDecoder(
                            new Jackson2JsonDecoder(mapper, MediaType.APPLICATION_JSON));
                })
                .build();
    }

}
