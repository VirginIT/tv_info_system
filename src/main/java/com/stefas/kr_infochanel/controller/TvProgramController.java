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

@RestController
@RequestMapping("/api/programs")
@CrossOrigin(origins = "*")
public class TvProgramController {

    private final TvProgramService service;

    public TvProgramController(TvProgramService service) {
        this.service = service;
    }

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

    @GetMapping("/{id}")
    public ResponseEntity<TvProgramResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(toResponse(service.findById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('EDITOR','ADMIN')")
    public ResponseEntity<TvProgramResponse> create(@Valid @RequestBody TvProgramRequest request) {
        return ResponseEntity.status(201).body(toResponse(service.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('EDITOR','ADMIN')")
    public ResponseEntity<TvProgramResponse> update(@PathVariable Long id,
                                                    @Valid @RequestBody TvProgramRequest request) {
        return ResponseEntity.ok(toResponse(service.update(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('EDITOR','ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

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


