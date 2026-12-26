package ml.kalanblowso.enrollment.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.enrollment.domain.model.EnrollmentStatus;
import ml.kalanblowso.enrollment.infrastructure.adapter.out.persistence.jpa.entity.ClassAssignmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ClassAssignmentJpaRepository extends JpaRepository<ClassAssignmentEntity, UUID> {
    Optional<ClassAssignmentEntity> findFirstByEnrollmentIdAndActifTrue(UUID enrollmentId);

    @Query("""
            select ca.schoolClassId as classId, count(ca.id) as total
            from ClassAssignmentEntity ca, EnrollmentEntity e
            where ca.enrollmentId = e.id
              and ca.actif = true
              and e.statut = :status
              and e.schoolYearId = :schoolYearId
            group by ca.schoolClassId
            """)
    List<ClassEnrollmentCountProjection> countActiveBySchoolYear(@Param("schoolYearId") UUID schoolYearId,
                                                                 @Param("status") EnrollmentStatus status);

    @Query("""
            select count(ca.id)
            from ClassAssignmentEntity ca, EnrollmentEntity e
            where ca.schoolClassId = :classId
              and ca.actif = true
              and ca.enrollmentId = e.id
              and e.statut = :status
            """)
    long countActiveByClassIdAndStatus(@Param("classId") UUID classId, @Param("status") EnrollmentStatus status);

    @Query("""
            select ca.schoolClassId as classId, coalesce(l.sex, 'NON_RENSEIGNE') as sex, count(ca.id) as total
            from ClassAssignmentEntity ca, EnrollmentEntity e, ml.kalanblowso.studentregistry.infrastructure.adapter.out.persistence.jpa.entity.LearnerEntity l
            where ca.enrollmentId = e.id
              and e.learnerId = l.id
              and ca.actif = true
              and e.statut = :status
              and e.schoolYearId = :schoolYearId
            group by ca.schoolClassId, coalesce(l.sex, 'NON_RENSEIGNE')
            """)
    List<ClassEnrollmentSexCountProjection> countActiveBySchoolYearGroupedBySex(@Param("schoolYearId") UUID schoolYearId,
                                                                                @Param("status") EnrollmentStatus status);
}
