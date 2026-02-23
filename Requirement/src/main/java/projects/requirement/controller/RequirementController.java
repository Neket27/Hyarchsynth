package projects.requirement.controller;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import projects.requirement.dto.CreateRequirementRequest;
import projects.requirement.dto.RequirementDTO;
import projects.requirement.service.RequirementService;

import java.util.List;
import java.util.UUID;

/**
 * REST контроллер для управления требованиями.
 *
 * Реализует endpoints согласно ТЗ Спринта 2, но включаем в Спринт 1
 * для полной функциональности сервиса.
 */
@RestController
@RequestMapping("/api/v1/requirements")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Requirements", description = "API для управления требованиями к архитектуре")
public class RequirementController {

    private final RequirementService requirementService;

    @PostMapping
    @Operation(summary = "Создать новое требование", description = "Создаёт требование с валидацией данных")
    public ResponseEntity<RequirementDTO> create(@Valid @RequestBody CreateRequirementRequest request) {
        log.info("Creating requirement: {}", request.title());
        RequirementDTO created = requirementService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    @Operation(summary = "Получить список требований", description = "Пагинированный список всех требований")
    public ResponseEntity<Page<RequirementDTO>> getAll(
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        log.debug("Getting all requirements, page: {}", pageable.getPageNumber());
        return ResponseEntity.ok(requirementService.findAll(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить требование по ID")
    public ResponseEntity<RequirementDTO> getById(@PathVariable UUID id) {
        log.debug("Getting requirement by ID: {}", id);
        return ResponseEntity.ok(requirementService.findById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить требование")
    public ResponseEntity<RequirementDTO> update(
            @PathVariable UUID id,
            @Valid @RequestBody CreateRequirementRequest request) {
        log.info("Updating requirement: {}", id);
        return ResponseEntity.ok(requirementService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить требование (мягкое удаление)")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        log.info("Deleting requirement: {}", id);
        requirementService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/stats")
    @Operation(summary = "Получить статистику по требованиям")
    public ResponseEntity<RequirementStats> getStats() {
        return ResponseEntity.ok(requirementService.getStats());
    }

    @GetMapping("/type/{type}")
    @Operation(summary = "Получить требования по типу")
    public ResponseEntity<Page<RequirementDTO>> getByType(
            @PathVariable String type,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(requirementService.findByType(type, pageable));
    }

    /**
     * DTO для статистики
     */
    public record RequirementStats(
            Long total,
            Long functional,
            Long nonFunctional,
            Long active,
            Long highPriority
    ) {}
}