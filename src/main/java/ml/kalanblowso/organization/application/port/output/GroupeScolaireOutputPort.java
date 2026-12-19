package ml.kalanblowso.organization.application.port.output;

import ml.kalanblowso.organization.domain.model.GroupeScolaire;
import ml.kalanblowso.organization.domain.model.StatutGroupeScolaire;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.List;
import java.util.Optional;

public interface GroupeScolaireOutputPort {

    Optional<GroupeScolaire> findById(Id id);

    Optional<GroupeScolaire> findByCode(String code);

    List<GroupeScolaire> findAll();

    List<GroupeScolaire> findByStatut(StatutGroupeScolaire statut);

    boolean existsById(Id id);

    void save(GroupeScolaire groupeScolaire);

    void delete(GroupeScolaire groupeScolaire);

    void deleteById(Id id);
}
