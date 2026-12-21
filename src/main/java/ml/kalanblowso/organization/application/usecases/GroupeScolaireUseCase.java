package ml.kalanblowso.organization.application.usecases;

import ml.kalanblowso.organization.application.command.CreerGroupeScolaireCmd;
import ml.kalanblowso.organization.application.command.ModifierGroupeScolaireCmd;
import ml.kalanblowso.organization.application.command.ChangerStatutGroupeScolaireCmd;
import ml.kalanblowso.organization.domain.dto.GroupeScolaireDto;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.domain.vo.PageRequest;
import ml.kalanblowso.organization.domain.vo.PageResult;

import java.util.List;

public interface GroupeScolaireUseCase {
    Id creerGroupeScolaire(CreerGroupeScolaireCmd cmd);

    void modifierGroupeScolaire(ModifierGroupeScolaireCmd cmd);

    void supprimerGroupeScolaire(Id id);

    void changerStatutGroupeScolaire(ChangerStatutGroupeScolaireCmd cmd);

    GroupeScolaireDto getGroupeScolaireParId(Id id);

    GroupeScolaireDto getGroupeScolaireParCode(String code);

    PageResult<GroupeScolaireDto> listerGroupesScolaires(PageRequest pageRequest);

    List<GroupeScolaireDto> listerGroupesScolairesParStatut(String statut);
}
