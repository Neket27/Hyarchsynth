package projects.requirement.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * DTO для передачи требований через API.
 * Валидация соответствует best practices из отчёта (раздел 3.2).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequirementDTO {

    private UUID id;

    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must be less than 255 characters")
    private String title;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Type is required")
    private RequirementType type;

    @Size(max = 100)
    private String category;

    @Min(value = 0, message = "Priority must be between 0 and 5")
    @Max(value = 5, message = "Priority must be between 0 and 5")
    @Builder.Default
    private Integer priority = 0;

    private RequirementStatus status;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX")
    private Instant createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX")
    private Instant updatedAt;

    private String createdBy;

    private Integer version;

    private List<UUID> relatedRequirementIds;
}

