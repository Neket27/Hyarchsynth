package projects.requirement.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateRequirementRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 255, message = "Title must be less than 255 characters")
        String title,

        @NotBlank(message = "Description is required")
        String description,

        @Min(value = 0, message = "Priority must be between 0 and 5")
        @Max(value = 5, message = "Priority must be between 0 and 5")
        Integer priority,

        RequirementType type,

        String category
) {
}
