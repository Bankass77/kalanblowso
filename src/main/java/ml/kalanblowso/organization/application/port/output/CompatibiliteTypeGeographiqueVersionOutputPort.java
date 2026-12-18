package ml.kalanblowso.organization.application.port.output;

import ml.kalanblowso.organization.domain.model.CompatibiliteTypeGeographiqueVersion;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.List;
import java.util.Optional;

public interface CompatibiliteTypeGeographiqueVersionOutputPort {

    Optional<CompatibiliteTypeGeographiqueVersion> findById(Id id);

    List<CompatibiliteTypeGeographiqueVersion> findByAggregateId(Id aggregateId);

    boolean existsById(Id id);

    void save(CompatibiliteTypeGeographiqueVersion compatibiliteTypeGeographiqueVersion);
}
