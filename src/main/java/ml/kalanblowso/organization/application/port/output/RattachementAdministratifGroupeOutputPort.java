package ml.kalanblowso.organization.application.port.output;

import ml.kalanblowso.organization.domain.model.RattachementAdministratifGroupe;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.List;
import java.util.Optional;

public interface RattachementAdministratifGroupeOutputPort {

    Optional<RattachementAdministratifGroupe> findById(Id id);

    List<RattachementAdministratifGroupe> findAll();

    List<RattachementAdministratifGroupe> findByGroupeScolaireId(Id groupeScolaireId);

    List<RattachementAdministratifGroupe> findByStructureAdministrativeId(Id structureAdministrativeId);

    boolean existsById(Id id);

    void save(RattachementAdministratifGroupe rattachementAdministratifGroupe);

    void delete(RattachementAdministratifGroupe rattachementAdministratifGroupe);

    void deleteById(Id id);
}
