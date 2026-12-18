package ml.kalanblowso.organization.application.port.output;

import ml.kalanblowso.organization.domain.model.RattachementGroupeVersion;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.List;
import java.util.Optional;

public interface RattachementGroupeVersionOutputPort {

    Optional<RattachementGroupeVersion> findById(Id id);

    List<RattachementGroupeVersion> findByAggregateId(Id aggregateId);

    boolean existsById(Id id);

    void save(RattachementGroupeVersion rattachementGroupeVersion);
}
