package ml.kalanblowso.organization.application.port.output;

import ml.kalanblowso.organization.domain.model.Etablissement;
import ml.kalanblowso.organization.domain.model.StatutEtablissement;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EtablissementOutputPort {

    Optional<Etablissement> findById(Id id);

    Optional<Etablissement> findByCode(String code);

    Page<Etablissement> findAll(Pageable pageable);

    Page<Etablissement> findByStatut(StatutEtablissement statut, Pageable pageable);

    boolean existsById(Id id);

    void save(Etablissement etablissement);

    void delete(Etablissement etablissement);

    void deleteById(Id id);
}
