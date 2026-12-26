package ml.kalanblowso.enrollment.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.enrollment.infrastructure.adapter.out.persistence.jpa.entity.ClassAssignmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ClassAssignmentJpaRepository extends JpaRepository<ClassAssignmentEntity, UUID> {
    Optional<ClassAssignmentEntity> findFirstByEnrollmentIdAndActifTrue(UUID enrollmentId);
}
