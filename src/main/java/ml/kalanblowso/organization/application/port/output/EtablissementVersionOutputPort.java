package ml.kalanblowso.organization.application.port.output;

import ml.kalanblowso.organization.domain.model.EtablissementVersion;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.List;
import java.util.Optional;

public interface EtablissementVersionOutputPort {

    Optional<EtablissementVersion> findById(Id id);

    List<EtablissementVersion> findByAggregateId(Id aggregateId);

    boolean existsById(Id id);

    void save(EtablissementVersion etablissementVersion);
}
