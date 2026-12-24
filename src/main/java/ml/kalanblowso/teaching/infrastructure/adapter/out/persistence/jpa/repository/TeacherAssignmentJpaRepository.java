package ml.kalanblowso.teaching.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.teaching.infrastructure.adapter.out.persistence.jpa.entity.TeacherAssignmentJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TeacherAssignmentJpaRepository extends JpaRepository<TeacherAssignmentJpaEntity, UUID> {
    List<TeacherAssignmentJpaEntity> findByTeacherIdAndPeriod(UUID teacherId, String period);
}
