package com.stefas.kr_infochanel.dto;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * DTO для ответа об ошибке.
 * Используется для стандартизированного формата сообщений об ошибках.
 *
 * @param message основное сообщение об ошибке
 * @param timestamp время возникновения ошибки
 * @param details список детальных сообщений об ошибке
 * @author stefas
 */
public record ErrorResponse(
        String message,
        OffsetDateTime timestamp,
        List<String> details
) {
    /**
     * Создает объект ErrorResponse с текущим временем.
     *
     * @param message основное сообщение об ошибке
     * @param details список детальных сообщений об ошибке
     * @return новый объект ErrorResponse
     */
    public static ErrorResponse of(String message, List<String> details) {
        return new ErrorResponse(message, OffsetDateTime.now(), details);
    }
}


