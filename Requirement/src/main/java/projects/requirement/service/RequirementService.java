package projects.requirement.service;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import projects.requirement.controller.RequirementController;
import projects.requirement.dto.CreateRequirementRequest;
import projects.requirement.dto.RequirementDTO;
import projects.requirement.entity.Requirement;
import projects.requirement.entity.RequirementStatus;
import projects.requirement.entity.RequirementType;
import projects.requirement.exception.RequirementNotFoundException;
import projects.requirement.mapper.RequirementMapper;
import projects.requirement.repository.RequirementRepository;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class RequirementService {

    private final RequirementRepository repository;
    private final RequirementMapper mapper;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Transactional
    public RequirementDTO create(CreateRequirementRequest request) {
        Requirement requirement = mapper.toEntity(request);
        Requirement saved = repository.save(requirement);

        // Публикация события в Kafka
        publishEvent("REQUIREMENT_CREATED", saved);

        log.info("Requirement created: {}", saved.getId());
        return mapper.toDTO(saved);
    }

    @Transactional(readOnly = true)
    public Page<RequirementDTO> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public RequirementDTO findById(UUID id) {
        Requirement requirement = repository.findById(id)
                .orElseThrow(() -> new RequirementNotFoundException(id));
        return mapper.toDTO(requirement);
    }

    @Transactional
    public RequirementDTO update(UUID id, CreateRequirementRequest request) {
        Requirement requirement = repository.findById(id)
                .orElseThrow(() -> new RequirementNotFoundException(id));

        mapper.updateEntity(request, requirement);
        Requirement updated = repository.save(requirement);

        publishEvent("REQUIREMENT_UPDATED", updated);

        log.info("Requirement updated: {}", id);
        return mapper.toDTO(updated);
    }

    @Transactional
    public void delete(UUID id) {
        Requirement requirement = repository.findById(id)
                .orElseThrow(() -> new RequirementNotFoundException(id));

        requirement.setStatus(RequirementStatus.DELETED);
        repository.save(requirement);

        publishEvent("REQUIREMENT_DELETED", requirement);

        log.info("Requirement deleted: {}", id);
    }

    @Transactional(readOnly = true)
    public RequirementController.RequirementStats getStats() {
        Long total = repository.count();
        Long functional = repository.countByTypeAndStatus(RequirementType.FUNCTIONAL, RequirementStatus.ACTIVE);
        Long nonFunctional = repository.countByTypeAndStatus(RequirementType.NON_FUNCTIONAL, RequirementStatus.ACTIVE);
        Long active = repository.countByTypeAndStatus(null, RequirementStatus.ACTIVE);
        Long highPriority = (long) repository.findByPriorityGreaterThanEqual(4).size();

        return new RequirementController.RequirementStats(total, functional, nonFunctional, active, highPriority);
    }

    @Transactional(readOnly = true)
    public Page<RequirementDTO> findByType(String type, Pageable pageable) {
        RequirementType requirementType = RequirementType.valueOf(type.toUpperCase());
        return repository.findByType(requirementType, pageable).map(mapper::toDTO);
    }

    private void publishEvent(String eventType, Requirement requirement) {
        try {
            kafkaTemplate.send("requirements.events", requirement.getId().toString(),
                    mapper.toEventDTO(requirement, eventType));
            log.debug("Event published: {} for requirement {}", eventType, requirement.getId());
        } catch (Exception e) {
            log.error("Failed to publish event for requirement {}", requirement.getId(), e);
            // Не прерываем операцию при ошибке Kafka
        }
    }
}