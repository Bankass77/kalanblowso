package ml.kalanblowso.organization.application.port.output;

import ml.kalanblowso.organization.domain.model.RattachementAdministratifVersion;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.List;
import java.util.Optional;

public interface RattachementAdministratifVersionOutputPort {

    Optional<RattachementAdministratifVersion> findById(Id id);

    List<RattachementAdministratifVersion> findByAggregateId(Id aggregateId);

    boolean existsById(Id id);

    void save(RattachementAdministratifVersion rattachementAdministratifVersion);
}
