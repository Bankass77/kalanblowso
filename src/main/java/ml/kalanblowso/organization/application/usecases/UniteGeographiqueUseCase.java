package ml.kalanblowso.organization.application.usecases;

import ml.kalanblowso.organization.application.command.CreerUniteGeographiqueCmd;
import ml.kalanblowso.organization.application.command.ModifierUniteGeographiqueCmd;
import ml.kalanblowso.organization.application.command.ChangerStatutUniteGeographiqueCmd;
import ml.kalanblowso.organization.domain.dto.UniteGeographiqueDto;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.List;

public interface UniteGeographiqueUseCase {
    Id creerUniteGeographique(CreerUniteGeographiqueCmd cmd);

    void modifierUniteGeographique(ModifierUniteGeographiqueCmd cmd);

    void supprimerUniteGeographique(Id id);

    void changerStatutUniteGeographique(ChangerStatutUniteGeographiqueCmd cmd);

    UniteGeographiqueDto getUniteGeographiqueParId(Id id);

    UniteGeographiqueDto getUniteGeographiqueParCode(String code);

    List<UniteGeographiqueDto> listerUnitesGeographiques();

    List<UniteGeographiqueDto> listerUnitesGeographiquesParType(Id typeUniteGeographiqueId);

    List<UniteGeographiqueDto> listerUnitesGeographiquesParStatut(String statut);
}
