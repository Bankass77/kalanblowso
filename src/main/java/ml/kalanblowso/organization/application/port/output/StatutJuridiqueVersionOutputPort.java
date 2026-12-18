package ml.kalanblowso.organization.application.port.output;

import ml.kalanblowso.organization.domain.model.StatutJuridiqueVersion;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.List;
import java.util.Optional;

public interface StatutJuridiqueVersionOutputPort {

    Optional<StatutJuridiqueVersion> findById(Id id);

    List<StatutJuridiqueVersion> findByAggregateId(Id aggregateId);

    boolean existsById(Id id);

    void save(StatutJuridiqueVersion statutJuridiqueVersion);
}
