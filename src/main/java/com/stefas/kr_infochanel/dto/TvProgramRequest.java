package com.stefas.kr_infochanel.dto;

import jakarta.validation.constraints.*;

import java.time.OffsetDateTime;

/**
 * DTO для запроса создания или обновления телепрограммы.
 * Используется при создании и редактировании программ.
 *
 * @param title название программы
 * @param category категория программы
 * @param host имя ведущего программы
 * @param startTime время начала программы
 * @param durationMinutes длительность программы в минутах (от 5 до 600)
 * @param description описание программы (максимум 512 символов)
 * @param rating рейтинг программы (от 0.0 до 5.0)
 * @param liveBroadcast флаг прямой трансляции
 * @author stefas
 */
public record TvProgramRequest(
        @NotBlank String title,
        @NotBlank String category,
        @NotBlank String host,
        @NotNull OffsetDateTime startTime,
        @Min(5) @Max(600) int durationMinutes,
        @Size(max = 512) String description,
        @DecimalMin("0.0") @DecimalMax("5.0") double rating,
        boolean liveBroadcast
) {
}


