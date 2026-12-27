package ml.kalanblowso.academicstructure.application.port.output;

import ml.kalanblowso.academicstructure.domain.model.PedagogicalGroup;
import ml.kalanblowso.academicstructure.domain.vo.PedagogicalGroupId;
import ml.kalanblowso.academicstructure.domain.vo.SchoolClassId;

import java.util.List;
import java.util.Optional;

public interface PedagogicalGroupRepository {
    Optional<PedagogicalGroup> findById(PedagogicalGroupId id);
    List<PedagogicalGroup> findBySchoolClassId(SchoolClassId schoolClassId);
    void save(PedagogicalGroup group);
}
