package ml.kalanblowso.enrollment.infrastructure.adapter.out;

import ml.kalanblowso.enrollment.application.port.output.ClassAssignmentRepository;
import ml.kalanblowso.enrollment.domain.model.ClassAssignment;
import ml.kalanblowso.enrollment.domain.model.EnrollmentStatus;
import ml.kalanblowso.enrollment.infrastructure.adapter.out.persistence.jpa.entity.ClassAssignmentEntity;
import ml.kalanblowso.enrollment.infrastructure.adapter.out.persistence.jpa.repository.ClassAssignmentJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class ClassAssignmentRepositoryAdapter implements ClassAssignmentRepository {

    private final ClassAssignmentJpaRepository jpaRepository;

    public ClassAssignmentRepositoryAdapter(ClassAssignmentJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<ClassAssignment> findActiveByEnrollmentId(UUID enrollmentId) {
        return jpaRepository.findFirstByEnrollmentIdAndActifTrue(enrollmentId).map(ClassAssignmentEntity::toDomaine);
    }

    @Override
    public void save(ClassAssignment assignment) {
        jpaRepository.save(ClassAssignmentEntity.fromDomaine(assignment));
    }

    @Override
    public List<ClassEnrollmentCount> countActiveValidatedBySchoolYear(UUID schoolYearId) {
        return countBySchoolYearAndStatus(schoolYearId, EnrollmentStatus.ACTIVE);
    }

    @Override
    public List<ClassEnrollmentCount> countBySchoolYearAndStatus(UUID schoolYearId, EnrollmentStatus status) {
        return jpaRepository.countActiveBySchoolYear(schoolYearId, status)
                .stream()
                .map(p -> new ClassEnrollmentCount(p.getClassId(), p.getTotal()))
                .toList();
    }

    @Override
    public long countActiveByClassId(UUID classId) {
        return jpaRepository.countActiveByClassIdAndStatus(classId, EnrollmentStatus.ACTIVE);
    }

    @Override
    public List<ClassEnrollmentSexCount> countActiveValidatedBySchoolYearGroupedBySex(UUID schoolYearId) {
        return jpaRepository.countActiveBySchoolYearGroupedBySex(schoolYearId, EnrollmentStatus.ACTIVE)
                .stream()
                .map(p -> new ClassEnrollmentSexCount(p.getClassId(), p.getSex() == null ? "NON_RENSEIGNE" : p.getSex(), p.getTotal()))
                .toList();
    }
}
