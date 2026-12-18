package ml.kalanblowso.organization.application.port.output;

import ml.kalanblowso.organization.domain.model.RattachementGeographiqueEtablissementVersion;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.List;
import java.util.Optional;

public interface RattachementGeographiqueEtablissementVersionOutputPort {

    Optional<RattachementGeographiqueEtablissementVersion> findById(Id id);

    List<RattachementGeographiqueEtablissementVersion> findByAggregateId(Id aggregateId);

    boolean existsById(Id id);

    void save(RattachementGeographiqueEtablissementVersion rattachementGeographiqueEtablissementVersion);
}
