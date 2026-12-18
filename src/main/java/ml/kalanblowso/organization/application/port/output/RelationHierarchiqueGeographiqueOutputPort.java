package ml.kalanblowso.organization.application.port.output;

import ml.kalanblowso.organization.domain.model.RelationHierarchiqueGeographique;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.List;
import java.util.Optional;

public interface RelationHierarchiqueGeographiqueOutputPort {

    Optional<RelationHierarchiqueGeographique> findById(Id id);

    List<RelationHierarchiqueGeographique> findAll();

    List<RelationHierarchiqueGeographique> findByUniteParentId(Id uniteParentId);

    List<RelationHierarchiqueGeographique> findByUniteEnfantId(Id uniteEnfantId);

    boolean existsById(Id id);

    void save(RelationHierarchiqueGeographique relationHierarchiqueGeographique);

    void delete(RelationHierarchiqueGeographique relationHierarchiqueGeographique);

    void deleteById(Id id);
}
