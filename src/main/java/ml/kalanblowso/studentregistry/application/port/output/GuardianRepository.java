package ml.kalanblowso.studentregistry.application.port.output;

import ml.kalanblowso.studentregistry.domain.model.Guardian;

import java.util.Optional;
import java.util.UUID;

public interface GuardianRepository {
    Optional<Guardian> findById(UUID id);
    Optional<Guardian> findByPersonRefTypeAndPersonRefId(String personRefType, UUID personRefId);
    void save(Guardian guardian);
}
