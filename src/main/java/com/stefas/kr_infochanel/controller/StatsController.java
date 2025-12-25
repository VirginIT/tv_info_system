package com.stefas.kr_infochanel.controller;

import com.stefas.kr_infochanel.service.StatsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Контроллер для получения статистики системы.
 * Предоставляет аналитические данные о пользователях и телепрограммах.
 *
 * @author stefas
 */
@RestController
@RequestMapping("/api/stats")
@CrossOrigin(origins = "*")
public class StatsController {

    private final StatsService statsService;

    /**
     * Конструктор контроллера статистики.
     *
     * @param statsService сервис для получения статистики
     */
    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    /**
     * Возвращает статистику системы.
     * Включает информацию о пользователях, программах, рейтингах и категориях.
     *
     * @return карта со статистическими данными
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> stats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", statsService.totalUsers());
        stats.put("averageWaitMinutes", statsService.averageWaitMinutes());
        stats.put("totalPrograms", statsService.totalPrograms());
        stats.put("liveProgramsCount", statsService.liveProgramsCount());
        stats.put("averageRating", statsService.averageRating());
        stats.put("programsByCategory", statsService.programsByCategory());
        stats.put("mostPopularCategory", statsService.mostPopularCategory());
        stats.put("upcomingProgramsCount", statsService.upcomingProgramsCount());
        return ResponseEntity.ok(stats);
    }
}


