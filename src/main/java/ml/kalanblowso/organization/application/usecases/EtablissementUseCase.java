package ml.kalanblowso.organization.application.usecases;

import ml.kalanblowso.organization.application.command.CreerEtablissementCmd;
import ml.kalanblowso.organization.application.command.ModifierEtablissementCmd;
import ml.kalanblowso.organization.application.command.ChangerStatutEtablissementCmd;
import ml.kalanblowso.organization.domain.dto.EtablissementDto;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.List;

public interface EtablissementUseCase {
    Id creerEtablissement(CreerEtablissementCmd cmd);

    void modifierEtablissement(ModifierEtablissementCmd cmd);

    void supprimerEtablissement(Id id);

    void changerStatutEtablissement(ChangerStatutEtablissementCmd cmd);

    EtablissementDto getEtablissementParId(Id id);

    EtablissementDto getEtablissementParCode(String code);

    List<EtablissementDto> listerEtablissements();

    List<EtablissementDto> listerEtablissementsParStatut(String statut);
}
