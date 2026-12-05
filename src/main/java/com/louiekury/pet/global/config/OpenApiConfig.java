package com.louiekury.pet.global.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI petOpenApi() {
        return new OpenAPI().info(new Info().title("루이쿠리 반려동물 API").version("1.0"))
            .components(new Components().addSecuritySchemes("bearerAuth",
                new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")
                    .description("Gateway로 요청할 때 Auth Access Token을 입력합니다. 내부 인증 헤더는 Gateway가 전달합니다.")));
    }
}
