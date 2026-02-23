package projects.requirement.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import projects.requirement.entity.Requirement;
import projects.requirement.entity.RequirementStatus;
import projects.requirement.entity.RequirementType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RequirementRepository extends JpaRepository<Requirement, UUID> {

    Page<Requirement> findByStatus(RequirementStatus status, Pageable pageable);

    Page<Requirement> findByType(RequirementType type, Pageable pageable);

    List<Requirement> findByPriorityGreaterThanEqual(Integer priority);

    @Query("SELECT r FROM Requirement r WHERE r.status = :status ORDER BY r.priority DESC, r.createdAt DESC")
    Page<Requirement> findActiveRequirements(@Param("status") RequirementStatus status, Pageable pageable);

    @Query("""
        SELECT COUNT(r) FROM Requirement r 
        WHERE r.type = :type AND r.status = :status
    """)
    Long countByTypeAndStatus(@Param("type") RequirementType type, @Param("status") RequirementStatus status);

    Optional<Requirement> findByIdAndStatus(UUID id, RequirementStatus status);
}