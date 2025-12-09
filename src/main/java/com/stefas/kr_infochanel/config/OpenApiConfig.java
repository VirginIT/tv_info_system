package com.stefas.kr_infochanel.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI infoChannelApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Информационно-справочная система телеканала")
                        .description("""
                                REST API для управления сеткой вещания телеканала, \
                                пользователями и аналитикой. Используйте авторизацию Bearer JWT \
                                для всех защищенных запросов.
                                """)
                        .version("1.0.0")
                        .license(new License().name("MIT")));
    }
}


