package ml.kalanblowso.organization.application.port.output;

import ml.kalanblowso.organization.domain.model.RelationHierarchiqueGeographiqueVersion;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.List;
import java.util.Optional;

public interface RelationHierarchiqueGeographiqueVersionOutputPort {

    Optional<RelationHierarchiqueGeographiqueVersion> findById(Id id);

    List<RelationHierarchiqueGeographiqueVersion> findByAggregateId(Id aggregateId);

    boolean existsById(Id id);

    void save(RelationHierarchiqueGeographiqueVersion relationHierarchiqueGeographiqueVersion);
}
