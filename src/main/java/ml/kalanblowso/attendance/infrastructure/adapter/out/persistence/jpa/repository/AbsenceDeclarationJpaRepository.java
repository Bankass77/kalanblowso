package ml.kalanblowso.attendance.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.attendance.infrastructure.adapter.out.persistence.jpa.entity.AbsenceDeclarationJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AbsenceDeclarationJpaRepository extends JpaRepository<AbsenceDeclarationJpaEntity, UUID> {
    List<AbsenceDeclarationJpaEntity> findByLearnerId(UUID learnerId);
}
