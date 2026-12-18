package ml.kalanblowso.organization.application.port.output;

import ml.kalanblowso.organization.domain.model.TypeUniteGeographique;
import ml.kalanblowso.organization.domain.model.StatutReference;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TypeUniteGeographiqueOutputPort {

    Optional<TypeUniteGeographique> findById(Id id);

    Optional<TypeUniteGeographique> findByCode(String code);

    Page<TypeUniteGeographique> findAll(Pageable pageable);

    Page<TypeUniteGeographique> findByStatut(StatutReference statut, Pageable pageable);

    boolean existsById(Id id);

    void save(TypeUniteGeographique typeUniteGeographique);

    void delete(TypeUniteGeographique typeUniteGeographique);

    void deleteById(Id id);
}
