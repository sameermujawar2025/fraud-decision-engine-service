package com.tao.orchestrator.config;

import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.OpenAPI;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

	@Bean
    public OpenAPI api() {
        return new OpenAPI()
                .info(new Info()
                        .title("FDA Orchestrator Service")
                        .version("1.0.0")
                        .description("Orchestrates feature → rules → ML real-time fraud detection")
                );
    }
}
