package ml.kalanblowso.attendance.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.attendance.infrastructure.adapter.out.persistence.jpa.entity.TeacherAbsenceJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TeacherAbsenceJpaRepository extends JpaRepository<TeacherAbsenceJpaEntity, UUID> {
    List<TeacherAbsenceJpaEntity> findByTeacherId(UUID teacherId);
    List<TeacherAbsenceJpaEntity> findByAccountId(String accountId);
}
