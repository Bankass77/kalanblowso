package ml.kalanblowso.academicstructure.application.port.output;

import ml.kalanblowso.academicstructure.domain.model.Program;
import ml.kalanblowso.academicstructure.domain.vo.ProgramId;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProgramRepository {
    Optional<Program> findById(ProgramId id);
    Optional<Program> findByCode(String code);
    List<Program> findByEtablissementId(String etablissementId);
    void save(Program program);
    void deleteById(UUID id);
}
