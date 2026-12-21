package ml.kalanblowso.educationreference.application.port.output;

import ml.kalanblowso.educationreference.domain.model.ReferenceVersion;
import ml.kalanblowso.educationreference.domain.vo.ReferenceId;

import java.util.Optional;

public interface ReferenceVersionRepository {
    Optional<ReferenceVersion> findById(ReferenceId id);
    void save(ReferenceVersion version);
}
