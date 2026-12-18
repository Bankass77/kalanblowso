package ml.kalanblowso.organization.application.usecases;

import ml.kalanblowso.organization.application.command.ActiverDesactiverReferentielCmd;
import ml.kalanblowso.organization.application.command.CreerStatutJuridiqueCmd;
import ml.kalanblowso.organization.application.command.CreerTypeEtablissementCmd;
import ml.kalanblowso.organization.application.command.CreerTypeStructureAdministrativeCmd;
import ml.kalanblowso.organization.application.command.CreerTypeUniteGeographiqueCmd;
import ml.kalanblowso.organization.application.command.ModifierStatutJuridiqueCmd;
import ml.kalanblowso.organization.application.command.ModifierTypeEtablissementCmd;
import ml.kalanblowso.organization.application.command.ModifierTypeStructureAdministrativeCmd;
import ml.kalanblowso.organization.application.command.ModifierTypeUniteGeographiqueCmd;
import ml.kalanblowso.organization.domain.dto.ReferentielDto;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.List;

public interface ReferentielUseCase {
    Id creerTypeEtablissement(CreerTypeEtablissementCmd cmd);

    void modifierTypeEtablissement(ModifierTypeEtablissementCmd cmd);

    Id creerTypeStructureAdministrative(CreerTypeStructureAdministrativeCmd cmd);

    void modifierTypeStructureAdministrative(ModifierTypeStructureAdministrativeCmd cmd);

    Id creerTypeUniteGeographique(CreerTypeUniteGeographiqueCmd cmd);

    void modifierTypeUniteGeographique(ModifierTypeUniteGeographiqueCmd cmd);

    Id creerStatutJuridique(CreerStatutJuridiqueCmd cmd);

    void modifierStatutJuridique(ModifierStatutJuridiqueCmd cmd);

    void activerDesactiverReferentiel(ActiverDesactiverReferentielCmd cmd);

    ReferentielDto getReferentielParId(Id id);

    ReferentielDto getReferentielParCode(String code, String typeReferentiel);

    List<ReferentielDto> listerReferentiels(String typeReferentiel);

    List<ReferentielDto> listerReferentielsActifs(String typeReferentiel);
}
