package ml.kalanblowso.organization.application.port.output;

import ml.kalanblowso.organization.domain.model.TypeStructureAdministrative;
import ml.kalanblowso.organization.domain.model.StatutReference;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TypeStructureAdministrativeOutputPort {

    Optional<TypeStructureAdministrative> findById(Id id);

    Optional<TypeStructureAdministrative> findByCode(String code);

    Page<TypeStructureAdministrative> findAll(Pageable pageable);

    Page<TypeStructureAdministrative> findByStatut(StatutReference statut, Pageable pageable);

    boolean existsById(Id id);

    void save(TypeStructureAdministrative typeStructureAdministrative);

    void delete(TypeStructureAdministrative typeStructureAdministrative);

    void deleteById(Id id);
}
