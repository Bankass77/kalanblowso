package ml.kalanblowso.academicstructure.application.port.output;

import ml.kalanblowso.academicstructure.domain.model.ProgramLevelSubject;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProgramLevelSubjectRepository {
    Optional<ProgramLevelSubject> findById(UUID id);
    List<ProgramLevelSubject> findByProgramLevelId(UUID programLevelId);
    Optional<ProgramLevelSubject> findByProgramLevelAndSubject(UUID programLevelId, UUID subjectId);
    void save(ProgramLevelSubject programLevelSubject);
    void deleteById(UUID id);
    void deleteByProgramLevelId(UUID programLevelId);
    void deleteBySubjectId(UUID subjectId);
    boolean existsByProgramLevelAndSubject(UUID programLevelId, UUID subjectId);
    boolean existsBySubjectId(UUID subjectId);
}
