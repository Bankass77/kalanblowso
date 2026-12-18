package ml.kalanblowso.organization.application.port.output;

import ml.kalanblowso.organization.domain.model.UniteGeographiqueVersion;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.List;
import java.util.Optional;

public interface UniteGeographiqueVersionOutputPort {

    Optional<UniteGeographiqueVersion> findById(Id id);

    List<UniteGeographiqueVersion> findByAggregateId(Id aggregateId);

    boolean existsById(Id id);

    void save(UniteGeographiqueVersion uniteGeographiqueVersion);
}
