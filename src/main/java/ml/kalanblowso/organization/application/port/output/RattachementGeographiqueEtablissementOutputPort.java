package ml.kalanblowso.organization.application.port.output;

import ml.kalanblowso.organization.domain.model.RattachementGeographiqueEtablissement;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.List;
import java.util.Optional;

public interface RattachementGeographiqueEtablissementOutputPort {

    Optional<RattachementGeographiqueEtablissement> findById(Id id);

    List<RattachementGeographiqueEtablissement> findAll();

    List<RattachementGeographiqueEtablissement> findByEtablissementId(Id etablissementId);

    List<RattachementGeographiqueEtablissement> findByCommuneId(Id communeId);

    boolean existsById(Id id);

    void save(RattachementGeographiqueEtablissement rattachementGeographiqueEtablissement);

    void delete(RattachementGeographiqueEtablissement rattachementGeographiqueEtablissement);

    void deleteById(Id id);
}
