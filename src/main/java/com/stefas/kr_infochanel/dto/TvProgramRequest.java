package com.stefas.kr_infochanel.dto;

import jakarta.validation.constraints.*;

import java.time.OffsetDateTime;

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


