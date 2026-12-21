package ml.kalanblowso.organization.application.port.output;

import ml.kalanblowso.organization.domain.model.UniteGeographique;
import ml.kalanblowso.organization.domain.model.StatutUniteGeographique;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.domain.vo.PageRequest;
import ml.kalanblowso.organization.domain.vo.PageResult;

import java.util.List;
import java.util.Optional;

public interface UniteGeographiqueOutputPort {

    Optional<UniteGeographique> findById(Id id);

    Optional<UniteGeographique> findByCode(String code);

    PageResult<UniteGeographique> findAll(PageRequest pageRequest);

    List<UniteGeographique> findByStatut(StatutUniteGeographique statut);

    List<UniteGeographique> findByTypeUniteGeographiqueId(Id typeUniteGeographiqueId);

    boolean existsById(Id id);

    void save(UniteGeographique uniteGeographique);

    void delete(UniteGeographique uniteGeographique);

    void deleteById(Id id);
}
