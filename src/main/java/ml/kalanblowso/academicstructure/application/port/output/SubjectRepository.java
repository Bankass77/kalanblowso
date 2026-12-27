package ml.kalanblowso.academicstructure.application.port.output;

import ml.kalanblowso.academicstructure.domain.model.Subject;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SubjectRepository {
    Optional<Subject> findById(UUID id);
    List<Subject> findByEtablissementId(UUID etablissementId);
    Optional<Subject> findByEtablissementAndCode(UUID etablissementId, String code);
    void save(Subject subject);
    void deleteById(UUID id);
}
