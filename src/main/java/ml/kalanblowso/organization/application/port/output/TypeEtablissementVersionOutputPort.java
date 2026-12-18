package ml.kalanblowso.organization.application.port.output;

import ml.kalanblowso.organization.domain.model.TypeEtablissementVersion;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.List;
import java.util.Optional;

public interface TypeEtablissementVersionOutputPort {

    Optional<TypeEtablissementVersion> findById(Id id);

    List<TypeEtablissementVersion> findByAggregateId(Id aggregateId);

    boolean existsById(Id id);

    void save(TypeEtablissementVersion typeEtablissementVersion);
}
