package ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.entity.ProgramLevelSubjectEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProgramLevelSubjectJpaRepository extends JpaRepository<ProgramLevelSubjectEntity, UUID> {
    Optional<ProgramLevelSubjectEntity> findByProgramLevelIdAndSubjectId(UUID programLevelId, UUID subjectId);
    List<ProgramLevelSubjectEntity> findByProgramLevelId(UUID programLevelId);
    boolean existsByProgramLevelIdAndSubjectId(UUID programLevelId, UUID subjectId);
    boolean existsBySubjectId(UUID subjectId);
    void deleteByProgramLevelId(UUID programLevelId);
}
