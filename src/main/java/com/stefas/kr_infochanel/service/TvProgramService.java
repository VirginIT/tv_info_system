package com.stefas.kr_infochanel.service;

import com.stefas.kr_infochanel.dto.TvProgramRequest;
import com.stefas.kr_infochanel.model.TvProgram;
import com.stefas.kr_infochanel.repository.TvProgramRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TvProgramService {

    private final TvProgramRepository repository;

    public TvProgramService(TvProgramRepository repository) {
        this.repository = repository;
    }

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

    public TvProgram findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Программа с id=%d не найдена".formatted(id)));
    }

    @Transactional
    public TvProgram create(TvProgramRequest request) {
        TvProgram program = new TvProgram();
        apply(program, request);
        return repository.save(program);
    }

    @Transactional
    public TvProgram update(Long id, TvProgramRequest request) {
        TvProgram program = findById(id);
        apply(program, request);
        return repository.save(program);
    }

    @Transactional
    public void delete(Long id) {
        TvProgram program = findById(id);
        repository.delete(program);
    }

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

    private Sort resolveSort(String sortBy, String direction) {
        String safeSort = switch (sortBy == null ? "" : sortBy) {
            case "title", "category", "host", "startTime", "rating" -> sortBy;
            default -> "startTime";
        };
        Sort.Direction dir = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return Sort.by(dir, safeSort);
    }

    private String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}


