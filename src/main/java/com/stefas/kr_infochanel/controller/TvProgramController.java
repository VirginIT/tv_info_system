package com.stefas.kr_infochanel.controller;

import com.stefas.kr_infochanel.dto.TvProgramRequest;
import com.stefas.kr_infochanel.dto.TvProgramResponse;
import com.stefas.kr_infochanel.model.TvProgram;
import com.stefas.kr_infochanel.service.TvProgramService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Контроллер для управления телепрограммами.
 * Предоставляет CRUD операции для телепрограмм с поддержкой фильтрации и сортировки.
 * Создание, обновление и удаление доступны только для редакторов и администраторов.
 *
 * @author stefas
 */
@RestController
@RequestMapping("/api/programs")
@CrossOrigin(origins = "*")
public class TvProgramController {

    private final TvProgramService service;

    /**
     * Конструктор контроллера телепрограмм.
     *
     * @param service сервис для работы с телепрограммами
     */
    public TvProgramController(TvProgramService service) {
        this.service = service;
    }

    /**
     * Возвращает список телепрограмм с возможностью фильтрации и сортировки.
     * Доступен всем аутентифицированным пользователям.
     *
     * @param q поисковый запрос (поиск по названию, категории, ведущему, описанию)
     * @param category фильтр по категории
     * @param sortBy поле для сортировки (title, category, host, startTime, rating)
     * @param direction направление сортировки (asc или desc)
     * @return список телепрограмм
     */
    @GetMapping
    public ResponseEntity<List<TvProgramResponse>> list(@RequestParam(required = false) String q,
                                                        @RequestParam(required = false) String category,
                                                        @RequestParam(defaultValue = "startTime") String sortBy,
                                                        @RequestParam(defaultValue = "asc") String direction) {
        return ResponseEntity.ok(service.findAll(q, category, sortBy, direction)
                .stream()
                .map(this::toResponse)
                .toList());
    }

    /**
     * Возвращает телепрограмму по идентификатору.
     * Доступен всем аутентифицированным пользователям.
     *
     * @param id идентификатор программы
     * @return телепрограмма
     */
    @GetMapping("/{id}")
    public ResponseEntity<TvProgramResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(toResponse(service.findById(id)));
    }

    /**
     * Создает новую телепрограмму.
     * Доступен только для редакторов и администраторов.
     *
     * @param request данные для создания программы
     * @return созданная телепрограмма
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('EDITOR','ADMIN')")
    public ResponseEntity<TvProgramResponse> create(@Valid @RequestBody TvProgramRequest request) {
        return ResponseEntity.status(201).body(toResponse(service.create(request)));
    }

    /**
     * Обновляет существующую телепрограмму.
     * Доступен только для редакторов и администраторов.
     *
     * @param id идентификатор программы
     * @param request данные для обновления программы
     * @return обновленная телепрограмма
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('EDITOR','ADMIN')")
    public ResponseEntity<TvProgramResponse> update(@PathVariable Long id,
                                                    @Valid @RequestBody TvProgramRequest request) {
        return ResponseEntity.ok(toResponse(service.update(id, request)));
    }

    /**
     * Удаляет телепрограмму по идентификатору.
     * Доступен только для редакторов и администраторов.
     *
     * @param id идентификатор программы
     * @return пустой ответ со статусом 204
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('EDITOR','ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Преобразует сущность TvProgram в DTO TvProgramResponse.
     *
     * @param program сущность телепрограммы
     * @return DTO телепрограммы
     */
    private TvProgramResponse toResponse(TvProgram program) {
        return new TvProgramResponse(
                program.getId(),
                program.getTitle(),
                program.getCategory(),
                program.getHost(),
                program.getStartTime(),
                program.getDurationMinutes(),
                program.getDescription(),
                program.getRating(),
                program.isLiveBroadcast()
        );
    }
}


