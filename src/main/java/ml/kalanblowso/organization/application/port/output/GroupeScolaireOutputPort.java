package ml.kalanblowso.organization.application.port.output;

import ml.kalanblowso.organization.domain.model.GroupeScolaire;
import ml.kalanblowso.organization.domain.model.StatutGroupeScolaire;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface GroupeScolaireOutputPort {

    Optional<GroupeScolaire> findById(Id id);

    Optional<GroupeScolaire> findByCode(String code);

    Page<GroupeScolaire> findAll(Pageable pageable);

    Page<GroupeScolaire> findByStatut(StatutGroupeScolaire statut, Pageable pageable);

    boolean existsById(Id id);

    void save(GroupeScolaire groupeScolaire);

    void delete(GroupeScolaire groupeScolaire);

    void deleteById(Id id);
}
