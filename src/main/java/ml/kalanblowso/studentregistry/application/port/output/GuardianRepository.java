package ml.kalanblowso.studentregistry.application.port.output;

import ml.kalanblowso.studentregistry.domain.model.Guardian;

import java.util.Optional;
import java.util.UUID;

public interface GuardianRepository {
    Optional<Guardian> findById(UUID id);
    void save(Guardian guardian);
}
