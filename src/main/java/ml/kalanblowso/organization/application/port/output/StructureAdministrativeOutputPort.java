package ml.kalanblowso.organization.application.port.output;

import ml.kalanblowso.organization.domain.model.StructureAdministrative;
import ml.kalanblowso.organization.domain.model.StatutStructureAdministrative;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.domain.vo.PageRequest;
import ml.kalanblowso.organization.domain.vo.PageResult;

import java.util.List;
import java.util.Optional;

public interface StructureAdministrativeOutputPort {

    Optional<StructureAdministrative> findById(Id id);

    Optional<StructureAdministrative> findByCode(String code);

    PageResult<StructureAdministrative> findAll(PageRequest pageRequest);

    List<StructureAdministrative> findByStatut(StatutStructureAdministrative statut);

    boolean existsById(Id id);

    void save(StructureAdministrative structureAdministrative);

    void delete(StructureAdministrative structureAdministrative);

    void deleteById(Id id);
}
