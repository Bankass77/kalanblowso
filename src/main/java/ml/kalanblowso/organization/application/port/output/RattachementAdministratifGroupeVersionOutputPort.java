package ml.kalanblowso.organization.application.port.output;

import ml.kalanblowso.organization.domain.model.RattachementAdministratifGroupeVersion;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.List;
import java.util.Optional;

public interface RattachementAdministratifGroupeVersionOutputPort {

    Optional<RattachementAdministratifGroupeVersion> findById(Id id);

    List<RattachementAdministratifGroupeVersion> findByAggregateId(Id aggregateId);

    boolean existsById(Id id);

    void save(RattachementAdministratifGroupeVersion rattachementAdministratifGroupeVersion);
}
