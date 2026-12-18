package ml.kalanblowso.organization.application.usecases;

import ml.kalanblowso.organization.application.command.CreerRattachementAdministratifCmd;
import ml.kalanblowso.organization.application.command.CreerRattachementAdministratifGroupeCmd;
import ml.kalanblowso.organization.application.command.CreerRattachementGroupeCmd;
import ml.kalanblowso.organization.application.command.CreerRattachementGeographiqueEtablissementCmd;
import ml.kalanblowso.organization.application.command.CreerRelationHierarchiqueGeographiqueCmd;
import ml.kalanblowso.organization.application.command.SupprimerRattachementCmd;
import ml.kalanblowso.organization.domain.dto.RattachementAdministratifDto;
import ml.kalanblowso.organization.domain.dto.RattachementAdministratifGroupeDto;
import ml.kalanblowso.organization.domain.dto.RattachementGroupeDto;
import ml.kalanblowso.organization.domain.dto.RattachementGeographiqueEtablissementDto;
import ml.kalanblowso.organization.domain.dto.RelationHierarchiqueGeographiqueDto;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.List;

public interface RattachementUseCase {
    Id creerRattachementAdministratif(CreerRattachementAdministratifCmd cmd);

    Id creerRattachementAdministratifGroupe(CreerRattachementAdministratifGroupeCmd cmd);

    Id creerRattachementGroupe(CreerRattachementGroupeCmd cmd);

    Id creerRattachementGeographiqueEtablissement(CreerRattachementGeographiqueEtablissementCmd cmd);

    Id creerRelationHierarchiqueGeographique(CreerRelationHierarchiqueGeographiqueCmd cmd);

    void supprimerRattachement(SupprimerRattachementCmd cmd);

    List<RattachementAdministratifDto> listerRattachementsAdministratifsParEtablissement(Id etablissementId);

    List<RattachementAdministratifDto> listerRattachementsAdministratifsParStructure(Id structureAdministrativeId);

    List<RattachementAdministratifGroupeDto> listerRattachementsAdministratifsGroupeParGroupeScolaire(Id groupeScolaireId);

    List<RattachementGroupeDto> listerRattachementsGroupesParEtablissement(Id etablissementId);

    List<RattachementGroupeDto> listerRattachementsGroupesParGroupeScolaire(Id groupeScolaireId);

    List<RattachementGeographiqueEtablissementDto> listerRattachementsGeographiquesParEtablissement(Id etablissementId);

    List<RattachementGeographiqueEtablissementDto> listerRattachementsGeographiquesParCommune(Id communeId);

    List<RelationHierarchiqueGeographiqueDto> listerRelationsHierarchiquesParParent(Id uniteParentId);

    List<RelationHierarchiqueGeographiqueDto> listerRelationsHierarchiquesParEnfant(Id uniteEnfantId);
}
