package ml.kalanblowso.organization.application.port.output;

import ml.kalanblowso.organization.domain.model.TypeEtablissement;
import ml.kalanblowso.organization.domain.model.StatutReference;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TypeEtablissementOutputPort {

    Optional<TypeEtablissement> findById(Id id);

    Optional<TypeEtablissement> findByCode(String code);

    Page<TypeEtablissement> findAll(Pageable pageable);

    Page<TypeEtablissement> findByStatut(StatutReference statut, Pageable pageable);

    boolean existsById(Id id);

    void save(TypeEtablissement typeEtablissement);

    void delete(TypeEtablissement typeEtablissement);

    void deleteById(Id id);
}
