package ml.kalanblowso.organization.application.port.output;

import ml.kalanblowso.organization.domain.model.TypeUniteGeographique;
import ml.kalanblowso.organization.domain.model.StatutReference;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.domain.vo.PageRequest;
import ml.kalanblowso.organization.domain.vo.PageResult;

import java.util.List;
import java.util.Optional;

public interface TypeUniteGeographiqueOutputPort {

    Optional<TypeUniteGeographique> findById(Id id);

    Optional<TypeUniteGeographique> findByCode(String code);

    PageResult<TypeUniteGeographique> findAll(PageRequest pageRequest);

    List<TypeUniteGeographique> findByStatut(StatutReference statut);

    boolean existsById(Id id);

    void save(TypeUniteGeographique typeUniteGeographique);

    void delete(TypeUniteGeographique typeUniteGeographique);

    void deleteById(Id id);
}
