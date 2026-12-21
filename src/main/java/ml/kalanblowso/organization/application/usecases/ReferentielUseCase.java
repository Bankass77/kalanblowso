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
import ml.kalanblowso.organization.domain.vo.PageRequest;
import ml.kalanblowso.organization.domain.vo.PageResult;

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

    PageResult<ReferentielDto> listerReferentiels(String typeReferentiel, PageRequest pageRequest);

    PageResult<ReferentielDto> listerReferentielsActifs(String typeReferentiel, PageRequest pageRequest);
}
