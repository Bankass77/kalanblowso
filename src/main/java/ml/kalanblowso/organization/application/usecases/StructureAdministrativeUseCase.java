package ml.kalanblowso.organization.application.usecases;

import ml.kalanblowso.organization.application.command.CreerStructureAdministrativeCmd;
import ml.kalanblowso.organization.application.command.ModifierStructureAdministrativeCmd;
import ml.kalanblowso.organization.application.command.ChangerStatutStructureAdministrativeCmd;
import ml.kalanblowso.organization.domain.dto.StructureAdministrativeDto;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.List;

public interface StructureAdministrativeUseCase {
    Id creerStructureAdministrative(CreerStructureAdministrativeCmd cmd);

    void modifierStructureAdministrative(ModifierStructureAdministrativeCmd cmd);

    void supprimerStructureAdministrative(Id id);

    void changerStatutStructureAdministrative(ChangerStatutStructureAdministrativeCmd cmd);

    StructureAdministrativeDto getStructureAdministrativeParId(Id id);

    StructureAdministrativeDto getStructureAdministrativeParCode(String code);

    List<StructureAdministrativeDto> listerStructuresAdministratives();

    List<StructureAdministrativeDto> listerStructuresAdministrativesParStatut(String statut);
}
