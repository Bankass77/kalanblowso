package ml.kalanblowso.enrollment.infrastructure.adapter.out;

import ml.kalanblowso.enrollment.application.port.output.EnrollmentRepository;
import ml.kalanblowso.enrollment.domain.model.Enrollment;
import ml.kalanblowso.enrollment.domain.model.EnrollmentStatus;
import ml.kalanblowso.enrollment.domain.vo.EnrollmentId;
import ml.kalanblowso.enrollment.infrastructure.adapter.out.persistence.jpa.entity.EnrollmentEntity;
import ml.kalanblowso.enrollment.infrastructure.adapter.out.persistence.jpa.repository.EnrollmentJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class EnrollmentRepositoryAdapter implements EnrollmentRepository {

    private final EnrollmentJpaRepository jpaRepository;

    public EnrollmentRepositoryAdapter(EnrollmentJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<Enrollment> findById(EnrollmentId id) {
        return jpaRepository.findById(id.getId()).map(EnrollmentEntity::toDomaine);
    }

    @Override
    public List<Enrollment> findActiveByLearnerAndYear(UUID learnerId, UUID schoolYearId) {
        return jpaRepository.findByLearnerIdAndSchoolYearIdAndStatut(learnerId, schoolYearId,
                EnrollmentStatus.ACTIVE).stream()
                .map(EnrollmentEntity::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public List<Enrollment> findActiveByLearnerId(UUID learnerId) {
        return jpaRepository.findByLearnerIdAndStatut(learnerId, EnrollmentStatus.ACTIVE).stream()
                .map(EnrollmentEntity::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public List<Enrollment> findBySchoolYear(UUID schoolYearId) {
        return jpaRepository.findBySchoolYearId(schoolYearId).stream().map(EnrollmentEntity::toDomaine).toList();
    }

    @Override
    public List<Enrollment> findBySchoolYearAndStatus(UUID schoolYearId, EnrollmentStatus status) {
        return jpaRepository.findBySchoolYearIdAndStatut(schoolYearId, status).stream().map(EnrollmentEntity::toDomaine).toList();
    }

    @Override
    public void save(Enrollment enrollment) {
        jpaRepository.save(new EnrollmentEntity(
                enrollment.id().getId(), enrollment.learnerId(), enrollment.schoolYearId(),
                enrollment.statut(), enrollment.dateInscription()
        ));
    }
}
