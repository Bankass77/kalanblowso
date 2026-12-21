package ml.kalanblowso.organization.application.port.output;

import ml.kalanblowso.organization.domain.model.CompatibiliteTypeGeographique;
import ml.kalanblowso.organization.domain.model.StatutReference;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.domain.vo.PageRequest;
import ml.kalanblowso.organization.domain.vo.PageResult;

import java.util.List;
import java.util.Optional;

public interface CompatibiliteTypeGeographiqueOutputPort {

    Optional<CompatibiliteTypeGeographique> findById(Id id);

    PageResult<CompatibiliteTypeGeographique> findAll(PageRequest pageRequest);

    List<CompatibiliteTypeGeographique> findByTypeParentId(Id typeParentId);

    List<CompatibiliteTypeGeographique> findByTypeEnfantId(Id typeEnfantId);

    List<CompatibiliteTypeGeographique> findByStatut(StatutReference statut);

    boolean existsById(Id id);

    void save(CompatibiliteTypeGeographique compatibiliteTypeGeographique);

    void delete(CompatibiliteTypeGeographique compatibiliteTypeGeographique);

    void deleteById(Id id);
}
