package com.stefas.kr_infochanel.controller;

import com.stefas.kr_infochanel.dto.ErrorResponse;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Collections;
import java.util.List;

/**
 * Глобальный обработчик исключений.
 * Перехватывает исключения во всех контроллерах и возвращает стандартизированные ответы об ошибках.
 *
 * @author stefas
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Обрабатывает ошибки валидации параметров методов контроллеров.
     *
     * @param ex исключение валидации
     * @return ответ с деталями ошибок валидации
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        List<String> details = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .toList();
        return ResponseEntity.badRequest().body(ErrorResponse.of("Ошибка валидации", details));
    }

    /**
     * Обрабатывает ошибки нарушения ограничений валидации.
     *
     * @param ex исключение нарушения ограничений
     * @return ответ с деталями ошибок валидации
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException ex) {
        List<String> details = ex.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .toList();
        return ResponseEntity.badRequest().body(ErrorResponse.of("Ошибка валидации", details));
    }

    /**
     * Обрабатывает ошибки отсутствия сущности в базе данных.
     *
     * @param ex исключение отсутствия сущности
     * @return ответ со статусом 404
     */
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(EntityNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse.of(ex.getMessage(), Collections.emptyList()));
    }

    /**
     * Обрабатывает ошибки неверных аргументов.
     *
     * @param ex исключение неверного аргумента
     * @return ответ со статусом 400
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(ErrorResponse.of(ex.getMessage(), Collections.emptyList()));
    }

    /**
     * Обрабатывает все остальные необработанные исключения.
     *
     * @param ex исключение
     * @return ответ со статусом 500
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleDefault(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of("Внутренняя ошибка сервера", List.of(ex.getMessage())));
    }
}


