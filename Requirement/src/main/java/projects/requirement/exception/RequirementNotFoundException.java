package projects.requirement.exception;


import java.util.UUID;

public class RequirementNotFoundException extends RuntimeException {

    public RequirementNotFoundException(UUID id) {
        super("Requirement not found with id: " + id);
    }
}