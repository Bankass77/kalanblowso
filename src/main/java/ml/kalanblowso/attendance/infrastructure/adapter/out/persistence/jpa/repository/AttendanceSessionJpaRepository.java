package ml.kalanblowso.attendance.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.attendance.infrastructure.adapter.out.persistence.jpa.entity.AttendanceSessionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AttendanceSessionJpaRepository extends JpaRepository<AttendanceSessionJpaEntity, UUID> {
}
