package ml.kalanblowso.organization.application.port.output;

import ml.kalanblowso.organization.domain.model.TypeEtablissement;
import ml.kalanblowso.organization.domain.model.StatutReference;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.domain.vo.PageRequest;
import ml.kalanblowso.organization.domain.vo.PageResult;

import java.util.List;
import java.util.Optional;

public interface TypeEtablissementOutputPort {

    Optional<TypeEtablissement> findById(Id id);

    Optional<TypeEtablissement> findByCode(String code);

    PageResult<TypeEtablissement> findAll(PageRequest pageRequest);

    List<TypeEtablissement> findByStatut(StatutReference statut);

    boolean existsById(Id id);

    void save(TypeEtablissement typeEtablissement);

    void delete(TypeEtablissement typeEtablissement);

    void deleteById(Id id);
}
