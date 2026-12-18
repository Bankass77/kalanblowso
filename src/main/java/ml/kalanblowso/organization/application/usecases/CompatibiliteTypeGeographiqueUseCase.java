package ml.kalanblowso.organization.application.usecases;

import ml.kalanblowso.organization.application.command.CreerCompatibiliteTypeGeographiqueCmd;
import ml.kalanblowso.organization.application.command.SupprimerCompatibiliteTypeGeographiqueCmd;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.List;

public interface CompatibiliteTypeGeographiqueUseCase {
    Id creerCompatibilite(CreerCompatibiliteTypeGeographiqueCmd cmd);

    void supprimerCompatibilite(SupprimerCompatibiliteTypeGeographiqueCmd cmd);

    boolean estCompatible(Id typeParentId, Id typeEnfantId);

    List<Id> listerTypesParents(Id typeEnfantId);

    List<Id> listerTypesEnfants(Id typeParentId);
}
