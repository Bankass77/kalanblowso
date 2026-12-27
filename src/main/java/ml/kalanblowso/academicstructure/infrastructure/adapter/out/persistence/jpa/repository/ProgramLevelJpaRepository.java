package ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.entity.ProgramLevelEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProgramLevelJpaRepository extends JpaRepository<ProgramLevelEntity, UUID> {
    List<ProgramLevelEntity> findByProgramId(UUID programId);
    boolean existsByProgramIdAndOrdre(UUID programId, int ordre);
}
