package ml.kalanblowso.organization.application.port.output;

import ml.kalanblowso.organization.domain.model.RattachementGroupe;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.List;
import java.util.Optional;

public interface RattachementGroupeOutputPort {

    Optional<RattachementGroupe> findById(Id id);

    List<RattachementGroupe> findAll();

    List<RattachementGroupe> findByEtablissementId(Id etablissementId);

    List<RattachementGroupe> findByGroupeScolaireId(Id groupeScolaireId);

    boolean existsById(Id id);

    void save(RattachementGroupe rattachementGroupe);

    void delete(RattachementGroupe rattachementGroupe);

    void deleteById(Id id);
}
