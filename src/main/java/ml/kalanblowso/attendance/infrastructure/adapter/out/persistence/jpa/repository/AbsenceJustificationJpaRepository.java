package ml.kalanblowso.attendance.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.attendance.infrastructure.adapter.out.persistence.jpa.entity.AbsenceJustificationJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface AbsenceJustificationJpaRepository extends JpaRepository<AbsenceJustificationJpaEntity, UUID> {
}
