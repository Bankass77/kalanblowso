package ml.kalanblowso.academicstructure.application.port.output;

import ml.kalanblowso.academicstructure.domain.model.ProgramLevel;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProgramLevelRepository {
    Optional<ProgramLevel> findById(UUID id);
    List<ProgramLevel> findByProgramId(UUID programId);
    void save(ProgramLevel level);
    void deleteById(UUID id);
    boolean existsByProgramIdAndOrdre(UUID programId, int ordre);
}
