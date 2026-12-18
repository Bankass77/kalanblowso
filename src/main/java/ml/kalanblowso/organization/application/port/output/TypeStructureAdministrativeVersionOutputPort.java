package ml.kalanblowso.organization.application.port.output;

import ml.kalanblowso.organization.domain.model.TypeStructureAdministrativeVersion;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.List;
import java.util.Optional;

public interface TypeStructureAdministrativeVersionOutputPort {

    Optional<TypeStructureAdministrativeVersion> findById(Id id);

    List<TypeStructureAdministrativeVersion> findByAggregateId(Id aggregateId);

    boolean existsById(Id id);

    void save(TypeStructureAdministrativeVersion typeStructureAdministrativeVersion);
}
