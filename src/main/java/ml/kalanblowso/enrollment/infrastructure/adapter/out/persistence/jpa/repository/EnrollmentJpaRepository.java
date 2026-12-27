package ml.kalanblowso.enrollment.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.enrollment.domain.model.EnrollmentStatus;
import ml.kalanblowso.enrollment.infrastructure.adapter.out.persistence.jpa.entity.EnrollmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EnrollmentJpaRepository extends JpaRepository<EnrollmentEntity, UUID> {
    List<EnrollmentEntity> findByLearnerIdAndSchoolYearIdAndStatut(
            UUID learnerId, UUID schoolYearId, EnrollmentStatus statut);
    List<EnrollmentEntity> findByLearnerIdAndStatut(UUID learnerId, EnrollmentStatus statut);
    List<EnrollmentEntity> findBySchoolYearId(UUID schoolYearId);
    List<EnrollmentEntity> findBySchoolYearIdAndStatut(UUID schoolYearId, EnrollmentStatus statut);
}
