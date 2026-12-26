package ml.kalanblowso.academicstructure.application.usecases;

import ml.kalanblowso.academicstructure.domain.model.PedagogicalGroup;
import ml.kalanblowso.academicstructure.domain.model.PedagogicalGroupMembership;
import ml.kalanblowso.academicstructure.domain.vo.PedagogicalGroupId;
import ml.kalanblowso.academicstructure.domain.vo.SchoolClassId;

import java.util.List;
import java.util.UUID;

public interface PedagogicalGroupUseCase {
    PedagogicalGroupId createGroup(SchoolClassId classId, String code, String libelle);
    List<PedagogicalGroup> listByClass(SchoolClassId classId);
    UUID assignLearner(PedagogicalGroupId groupId, UUID learnerId);
    List<PedagogicalGroupMembership> listMembers(PedagogicalGroupId groupId);
}
