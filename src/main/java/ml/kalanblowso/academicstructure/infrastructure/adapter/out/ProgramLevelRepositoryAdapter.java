package ml.kalanblowso.academicstructure.infrastructure.adapter.out;

import ml.kalanblowso.academicstructure.application.port.output.ProgramLevelRepository;
import ml.kalanblowso.academicstructure.domain.model.ProgramLevel;
import ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.entity.ProgramLevelEntity;
import ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.repository.ProgramLevelJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class ProgramLevelRepositoryAdapter implements ProgramLevelRepository {

    private final ProgramLevelJpaRepository programLevelJpaRepository;

    public ProgramLevelRepositoryAdapter(ProgramLevelJpaRepository programLevelJpaRepository) {
        this.programLevelJpaRepository = programLevelJpaRepository;
    }

    @Override
    public Optional<ProgramLevel> findById(UUID id) {
        return programLevelJpaRepository.findById(id).map(ProgramLevelEntity::toDomaine);
    }

    @Override
    public List<ProgramLevel> findByProgramId(UUID programId) {
        return programLevelJpaRepository.findByProgramId(programId).stream().map(ProgramLevelEntity::toDomaine).toList();
    }

    @Override
    public void save(ProgramLevel level) {
        programLevelJpaRepository.save(ProgramLevelEntity.fromDomain(level));
    }

    @Override
    public void deleteById(UUID id) {
        programLevelJpaRepository.deleteById(id);
        programLevelJpaRepository.flush();
    }

    @Override
    public boolean existsByProgramIdAndOrdre(UUID programId, int ordre) {
        return programLevelJpaRepository.existsByProgramIdAndOrdre(programId, ordre);
    }
}
