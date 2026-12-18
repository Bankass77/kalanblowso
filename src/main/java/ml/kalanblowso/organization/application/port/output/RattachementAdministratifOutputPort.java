package ml.kalanblowso.organization.application.port.output;

import ml.kalanblowso.organization.domain.model.RattachementAdministratif;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.List;
import java.util.Optional;

public interface RattachementAdministratifOutputPort {

    Optional<RattachementAdministratif> findById(Id id);

    List<RattachementAdministratif> findAll();

    List<RattachementAdministratif> findByEtablissementId(Id etablissementId);

    List<RattachementAdministratif> findByStructureAdministrativeId(Id structureAdministrativeId);

    boolean existsById(Id id);

    void save(RattachementAdministratif rattachementAdministratif);

    void delete(RattachementAdministratif rattachementAdministratif);

    void deleteById(Id id);
}
