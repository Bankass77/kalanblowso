package ml.kalanblowso.organization.application.port.output;

import ml.kalanblowso.organization.domain.model.StatutJuridique;
import ml.kalanblowso.organization.domain.model.StatutReference;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface StatutJuridiqueOutputPort {

    Optional<StatutJuridique> findById(Id id);

    Optional<StatutJuridique> findByCode(String code);

    Page<StatutJuridique> findAll(Pageable pageable);

    Page<StatutJuridique> findByStatut(StatutReference statut, Pageable pageable);

    boolean existsById(Id id);

    void save(StatutJuridique statutJuridique);

    void delete(StatutJuridique statutJuridique);

    void deleteById(Id id);
}
