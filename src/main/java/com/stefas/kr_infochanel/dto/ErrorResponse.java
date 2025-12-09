package com.stefas.kr_infochanel.dto;

import java.time.OffsetDateTime;
import java.util.List;

public record ErrorResponse(
        String message,
        OffsetDateTime timestamp,
        List<String> details
) {
    public static ErrorResponse of(String message, List<String> details) {
        return new ErrorResponse(message, OffsetDateTime.now(), details);
    }
}


