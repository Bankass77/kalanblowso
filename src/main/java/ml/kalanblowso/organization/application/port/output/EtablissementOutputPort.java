package ml.kalanblowso.organization.application.port.output;

import ml.kalanblowso.organization.domain.model.Etablissement;
import ml.kalanblowso.organization.domain.model.StatutEtablissement;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.List;
import java.util.Optional;

public interface EtablissementOutputPort {

    Optional<Etablissement> findById(Id id);

    Optional<Etablissement> findByCode(String code);

    List<Etablissement> findAll();

    List<Etablissement> findByStatut(StatutEtablissement statut);

    boolean existsById(Id id);

    void save(Etablissement etablissement);

    void delete(Etablissement etablissement);

    void deleteById(Id id);
}
