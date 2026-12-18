package ml.kalanblowso.organization.application.port.output;

import ml.kalanblowso.organization.domain.model.UniteGeographique;
import ml.kalanblowso.organization.domain.model.StatutUniteGeographique;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UniteGeographiqueOutputPort {

    Optional<UniteGeographique> findById(Id id);

    Optional<UniteGeographique> findByCode(String code);

    Page<UniteGeographique> findAll(Pageable pageable);

    Page<UniteGeographique> findByStatut(StatutUniteGeographique statut, Pageable pageable);

    Page<UniteGeographique> findByTypeUniteGeographiqueId(Id typeUniteGeographiqueId, Pageable pageable);

    boolean existsById(Id id);

    void save(UniteGeographique uniteGeographique);

    void delete(UniteGeographique uniteGeographique);

    void deleteById(Id id);
}
