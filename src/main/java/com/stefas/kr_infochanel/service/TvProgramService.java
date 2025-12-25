package com.stefas.kr_infochanel.service;

import com.stefas.kr_infochanel.dto.TvProgramRequest;
import com.stefas.kr_infochanel.model.TvProgram;
import com.stefas.kr_infochanel.repository.TvProgramRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Сервис для работы с телепрограммами.
 * Реализует бизнес-логику управления телепрограммами с поддержкой поиска и сортировки.
 *
 * @author stefas
 */
@Service
public class TvProgramService {

    private final TvProgramRepository repository;

    /**
     * Конструктор сервиса телепрограмм.
     *
     * @param repository репозиторий для работы с телепрограммами
     */
    public TvProgramService(TvProgramRepository repository) {
        this.repository = repository;
    }

    /**
     * Возвращает список телепрограмм с возможностью фильтрации и сортировки.
     *
     * @param query поисковый запрос (поиск по названию, категории, ведущему, описанию)
     * @param category фильтр по категории
     * @param sortBy поле для сортировки
     * @param direction направление сортировки (asc или desc)
     * @return список телепрограмм
     */
    public List<TvProgram> findAll(String query, String category, String sortBy, String direction) {
        String normalizedQuery = normalize(query);
        String normalizedCategory = normalize(category);
        Sort sort = resolveSort(sortBy, direction);
        
        // Если нет фильтров, используем стандартный findAll с сортировкой
        if (normalizedQuery == null && normalizedCategory == null) {
            return repository.findAll(sort);
        }
        
        // Если есть фильтры, используем поиск
        return repository.search(normalizedQuery, normalizedCategory, sort);
    }

    /**
     * Находит телепрограмму по идентификатору.
     *
     * @param id идентификатор программы
     * @return найденная телепрограмма
     * @throws EntityNotFoundException если программа не найдена
     */
    public TvProgram findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Программа с id=%d не найдена".formatted(id)));
    }

    /**
     * Создает новую телепрограмму.
     *
     * @param request данные для создания программы
     * @return созданная телепрограмма
     */
    @Transactional
    public TvProgram create(TvProgramRequest request) {
        TvProgram program = new TvProgram();
        apply(program, request);
        return repository.save(program);
    }

    /**
     * Обновляет существующую телепрограмму.
     *
     * @param id идентификатор программы
     * @param request данные для обновления программы
     * @return обновленная телепрограмма
     * @throws EntityNotFoundException если программа не найдена
     */
    @Transactional
    public TvProgram update(Long id, TvProgramRequest request) {
        TvProgram program = findById(id);
        apply(program, request);
        return repository.save(program);
    }

    /**
     * Удаляет телепрограмму по идентификатору.
     *
     * @param id идентификатор программы
     * @throws EntityNotFoundException если программа не найдена
     */
    @Transactional
    public void delete(Long id) {
        TvProgram program = findById(id);
        repository.delete(program);
    }

    /**
     * Применяет данные из запроса к сущности телепрограммы.
     *
     * @param entity сущность телепрограммы
     * @param request данные из запроса
     */
    private void apply(TvProgram entity, TvProgramRequest request) {
        entity.setTitle(request.title());
        entity.setCategory(request.category());
        entity.setHost(request.host());
        entity.setStartTime(request.startTime());
        entity.setDurationMinutes(request.durationMinutes());
        entity.setDescription(request.description());
        entity.setRating(request.rating());
        entity.setLiveBroadcast(request.liveBroadcast());
    }

    /**
     * Разрешает параметры сортировки в объект Sort.
     * Валидирует поле сортировки и направление.
     *
     * @param sortBy поле для сортировки
     * @param direction направление сортировки (asc или desc)
     * @return объект Sort для Spring Data
     */
    private Sort resolveSort(String sortBy, String direction) {
        String safeSort = switch (sortBy == null ? "" : sortBy) {
            case "title", "category", "host", "startTime", "rating" -> sortBy;
            default -> "startTime";
        };
        Sort.Direction dir = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return Sort.by(dir, safeSort);
    }

    /**
     * Нормализует строковое значение (удаляет пробелы, проверяет на пустоту).
     *
     * @param value исходное значение
     * @return нормализованное значение или null, если значение пустое
     */
    private String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}


