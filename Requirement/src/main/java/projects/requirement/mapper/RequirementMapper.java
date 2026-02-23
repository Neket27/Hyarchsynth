package projects.requirement.mapper;

import org.mapstruct.Mapper;
import projects.requirement.dto.CreateRequirementRequest;
import projects.requirement.dto.RequirementDTO;
import projects.requirement.entity.Requirement;

import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import projects.requirement.dto.CreateRequirementRequest;
import projects.requirement.dto.RequirementDTO;
import projects.requirement.entity.Requirement;

@Mapper(componentModel = "spring")
public interface RequirementMapper {

    RequirementDTO toDTO(Requirement updated);

    Requirement toEntity(CreateRequirementRequest request);

    void updateEntity(CreateRequirementRequest request, @MappingTarget Requirement requirement);

    Object toEventDTO(Requirement requirement, String eventType);
}
