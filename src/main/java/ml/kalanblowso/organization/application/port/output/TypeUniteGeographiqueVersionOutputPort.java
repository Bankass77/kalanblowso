package ml.kalanblowso.organization.application.port.output;

import ml.kalanblowso.organization.domain.model.TypeUniteGeographiqueVersion;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.List;
import java.util.Optional;

public interface TypeUniteGeographiqueVersionOutputPort {

    Optional<TypeUniteGeographiqueVersion> findById(Id id);

    List<TypeUniteGeographiqueVersion> findByAggregateId(Id aggregateId);

    boolean existsById(Id id);

    void save(TypeUniteGeographiqueVersion typeUniteGeographiqueVersion);
}
