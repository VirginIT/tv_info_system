package com.stefas.kr_infochanel.dto;

import java.time.OffsetDateTime;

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


