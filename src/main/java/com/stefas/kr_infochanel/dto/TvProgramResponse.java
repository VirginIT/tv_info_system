package com.stefas.kr_infochanel.dto;

import java.time.OffsetDateTime;

/**
 * DTO для ответа с информацией о телепрограмме.
 * Используется для передачи данных о программе клиенту.
 *
 * @param id уникальный идентификатор программы
 * @param title название программы
 * @param category категория программы
 * @param host имя ведущего программы
 * @param startTime время начала программы
 * @param durationMinutes длительность программы в минутах
 * @param description описание программы
 * @param rating рейтинг программы
 * @param liveBroadcast флаг прямой трансляции
 * @author stefas
 */
public record TvProgramResponse(
        Long id,
        String title,
        String category,
        String host,
        OffsetDateTime startTime,
        int durationMinutes,
        String description,
        double rating,
        boolean liveBroadcast
) {
}


