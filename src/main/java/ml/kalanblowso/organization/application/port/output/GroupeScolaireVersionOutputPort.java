package ml.kalanblowso.organization.application.port.output;

import ml.kalanblowso.organization.domain.model.GroupeScolaireVersion;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.List;
import java.util.Optional;

public interface GroupeScolaireVersionOutputPort {

    Optional<GroupeScolaireVersion> findById(Id id);

    List<GroupeScolaireVersion> findByAggregateId(Id aggregateId);

    boolean existsById(Id id);

    void save(GroupeScolaireVersion groupeScolaireVersion);
}
