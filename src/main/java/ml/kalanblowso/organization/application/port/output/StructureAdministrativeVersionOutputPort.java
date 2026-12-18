package ml.kalanblowso.organization.application.port.output;

import ml.kalanblowso.organization.domain.model.StructureAdministrativeVersion;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.List;
import java.util.Optional;

public interface StructureAdministrativeVersionOutputPort {

    Optional<StructureAdministrativeVersion> findById(Id id);

    List<StructureAdministrativeVersion> findByAggregateId(Id aggregateId);

    boolean existsById(Id id);

    void save(StructureAdministrativeVersion structureAdministrativeVersion);
}
