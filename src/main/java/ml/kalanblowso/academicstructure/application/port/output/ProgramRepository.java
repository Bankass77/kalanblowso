package ml.kalanblowso.academicstructure.application.port.output;

import ml.kalanblowso.academicstructure.domain.model.Program;
import ml.kalanblowso.academicstructure.domain.vo.ProgramId;

import java.util.Optional;

public interface ProgramRepository {
    Optional<Program> findById(ProgramId id);
    Optional<Program> findByCode(String code);
    void save(Program program);
}
