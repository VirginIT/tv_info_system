package com.stefas.kr_infochanel.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Конфигурация OpenAPI/Swagger для документации API.
 * Настраивает метаданные API для отображения в Swagger UI.
 *
 * @author stefas
 */
@Configuration
public class OpenApiConfig {

    /**
     * Создает конфигурацию OpenAPI для документации API.
     * Определяет название, описание, версию и лицензию API.
     *
     * @return объект конфигурации OpenAPI
     */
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


