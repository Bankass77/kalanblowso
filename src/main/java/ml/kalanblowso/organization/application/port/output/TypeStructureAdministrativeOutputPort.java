package ml.kalanblowso.organization.application.port.output;

import ml.kalanblowso.organization.domain.model.TypeStructureAdministrative;
import ml.kalanblowso.organization.domain.model.StatutReference;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.domain.vo.PageRequest;
import ml.kalanblowso.organization.domain.vo.PageResult;

import java.util.List;
import java.util.Optional;

public interface TypeStructureAdministrativeOutputPort {

    Optional<TypeStructureAdministrative> findById(Id id);

    Optional<TypeStructureAdministrative> findByCode(String code);

    PageResult<TypeStructureAdministrative> findAll(PageRequest pageRequest);

    List<TypeStructureAdministrative> findByStatut(StatutReference statut);

    boolean existsById(Id id);

    void save(TypeStructureAdministrative typeStructureAdministrative);

    void delete(TypeStructureAdministrative typeStructureAdministrative);

    void deleteById(Id id);
}
