package ml.kalanblowso.organization.application.port.input;

import ml.kalanblowso.organization.application.usecases.RattachementUseCase;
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
import ml.kalanblowso.organization.domain.model.ModelValidation;
import ml.kalanblowso.organization.domain.model.PeriodeValidite;
import ml.kalanblowso.organization.domain.model.RattachementAdministratif;
import ml.kalanblowso.organization.domain.model.RattachementAdministratifGroupe;
import ml.kalanblowso.organization.domain.model.RattachementAdministratifVersion;
import ml.kalanblowso.organization.domain.model.RattachementAdministratifGroupeVersion;
import ml.kalanblowso.organization.domain.model.RattachementGroupe;
import ml.kalanblowso.organization.domain.model.RattachementGroupeVersion;
import ml.kalanblowso.organization.domain.model.RattachementGeographiqueEtablissement;
import ml.kalanblowso.organization.domain.model.RattachementGeographiqueEtablissementVersion;
import ml.kalanblowso.organization.domain.model.RelationHierarchiqueGeographique;
import ml.kalanblowso.organization.domain.model.RelationHierarchiqueGeographiqueVersion;
import ml.kalanblowso.organization.domain.model.MetadonneesVersion;
import ml.kalanblowso.organization.domain.model.PeriodeConnaissance;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.application.port.output.RattachementAdministratifOutputPort;
import ml.kalanblowso.organization.application.port.output.RattachementAdministratifGroupeOutputPort;
import ml.kalanblowso.organization.application.port.output.RattachementGroupeOutputPort;
import ml.kalanblowso.organization.application.port.output.RattachementGeographiqueEtablissementOutputPort;
import ml.kalanblowso.organization.application.port.output.RelationHierarchiqueGeographiqueOutputPort;
import ml.kalanblowso.organization.application.port.output.RattachementAdministratifVersionOutputPort;
import ml.kalanblowso.organization.application.port.output.RattachementAdministratifGroupeVersionOutputPort;
import ml.kalanblowso.organization.application.port.output.RattachementGroupeVersionOutputPort;
import ml.kalanblowso.organization.application.port.output.RattachementGeographiqueEtablissementVersionOutputPort;
import ml.kalanblowso.organization.application.port.output.RelationHierarchiqueGeographiqueVersionOutputPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Transactional
@Service
public class RattachementInputPort implements RattachementUseCase {

    private final RattachementAdministratifOutputPort rattachementAdministratifOutputPort;
    private final RattachementAdministratifGroupeOutputPort rattachementAdministratifGroupeOutputPort;
    private final RattachementGroupeOutputPort rattachementGroupeOutputPort;
    private final RattachementGeographiqueEtablissementOutputPort rattachementGeographiqueEtablissementOutputPort;
    private final RelationHierarchiqueGeographiqueOutputPort relationHierarchiqueGeographiqueOutputPort;
    private final RattachementAdministratifVersionOutputPort rattachementAdministratifVersionOutputPort;
    private final RattachementAdministratifGroupeVersionOutputPort rattachementAdministratifGroupeVersionOutputPort;
    private final RattachementGroupeVersionOutputPort rattachementGroupeVersionOutputPort;
    private final RattachementGeographiqueEtablissementVersionOutputPort rattachementGeographiqueEtablissementVersionOutputPort;
    private final RelationHierarchiqueGeographiqueVersionOutputPort relationHierarchiqueGeographiqueVersionOutputPort;

    public RattachementInputPort(
            RattachementAdministratifOutputPort rattachementAdministratifOutputPort,
            RattachementAdministratifGroupeOutputPort rattachementAdministratifGroupeOutputPort,
            RattachementGroupeOutputPort rattachementGroupeOutputPort,
            RattachementGeographiqueEtablissementOutputPort rattachementGeographiqueEtablissementOutputPort,
            RelationHierarchiqueGeographiqueOutputPort relationHierarchiqueGeographiqueOutputPort,
            RattachementAdministratifVersionOutputPort rattachementAdministratifVersionOutputPort,
            RattachementAdministratifGroupeVersionOutputPort rattachementAdministratifGroupeVersionOutputPort,
            RattachementGroupeVersionOutputPort rattachementGroupeVersionOutputPort,
            RattachementGeographiqueEtablissementVersionOutputPort rattachementGeographiqueEtablissementVersionOutputPort,
            RelationHierarchiqueGeographiqueVersionOutputPort relationHierarchiqueGeographiqueVersionOutputPort) {
        this.rattachementAdministratifOutputPort = rattachementAdministratifOutputPort;
        this.rattachementAdministratifGroupeOutputPort = rattachementAdministratifGroupeOutputPort;
        this.rattachementGroupeOutputPort = rattachementGroupeOutputPort;
        this.rattachementGeographiqueEtablissementOutputPort = rattachementGeographiqueEtablissementOutputPort;
        this.relationHierarchiqueGeographiqueOutputPort = relationHierarchiqueGeographiqueOutputPort;
        this.rattachementAdministratifVersionOutputPort = rattachementAdministratifVersionOutputPort;
        this.rattachementAdministratifGroupeVersionOutputPort = rattachementAdministratifGroupeVersionOutputPort;
        this.rattachementGroupeVersionOutputPort = rattachementGroupeVersionOutputPort;
        this.rattachementGeographiqueEtablissementVersionOutputPort = rattachementGeographiqueEtablissementVersionOutputPort;
        this.relationHierarchiqueGeographiqueVersionOutputPort = relationHierarchiqueGeographiqueVersionOutputPort;
    }

    private void saveAdministratifVersion(RattachementAdministratif r, UUID actorId, String reason, String operation) {
        Instant now = Instant.now();
        RattachementAdministratifVersion version = new RattachementAdministratifVersion(
                new Id(UUID.randomUUID()),
                r.id(),
                r,
                new MetadonneesVersion(
                        new PeriodeValidite(r.validite().debut(), r.validite().fin()),
                        new PeriodeConnaissance(now, null),
                        new Id(actorId),
                        reason,
                        operation
                )
        );
        rattachementAdministratifVersionOutputPort.save(version);
    }

    private void saveAdministratifGroupeVersion(RattachementAdministratifGroupe r, UUID actorId, String reason, String operation) {
        Instant now = Instant.now();
        RattachementAdministratifGroupeVersion version = new RattachementAdministratifGroupeVersion(
                new Id(UUID.randomUUID()),
                r.id(),
                r,
                new MetadonneesVersion(
                        new PeriodeValidite(r.validite().debut(), r.validite().fin()),
                        new PeriodeConnaissance(now, null),
                        new Id(actorId),
                        reason,
                        operation
                )
        );
        rattachementAdministratifGroupeVersionOutputPort.save(version);
    }

    private void saveGroupeVersion(RattachementGroupe r, UUID actorId, String reason, String operation) {
        Instant now = Instant.now();
        RattachementGroupeVersion version = new RattachementGroupeVersion(
                new Id(UUID.randomUUID()),
                r.id(),
                r,
                new MetadonneesVersion(
                        new PeriodeValidite(r.validite().debut(), r.validite().fin()),
                        new PeriodeConnaissance(now, null),
                        new Id(actorId),
                        reason,
                        operation
                )
        );
        rattachementGroupeVersionOutputPort.save(version);
    }

    private void saveGeographiqueVersion(RattachementGeographiqueEtablissement r, UUID actorId, String reason, String operation) {
        Instant now = Instant.now();
        RattachementGeographiqueEtablissementVersion version = new RattachementGeographiqueEtablissementVersion(
                new Id(UUID.randomUUID()),
                r.id(),
                r,
                new MetadonneesVersion(
                        new PeriodeValidite(r.validite().debut(), r.validite().fin()),
                        new PeriodeConnaissance(now, null),
                        new Id(actorId),
                        reason,
                        operation
                )
        );
        rattachementGeographiqueEtablissementVersionOutputPort.save(version);
    }

    private void saveRelationVersion(RelationHierarchiqueGeographique r, UUID actorId, String reason, String operation) {
        Instant now = Instant.now();
        RelationHierarchiqueGeographiqueVersion version = new RelationHierarchiqueGeographiqueVersion(
                new Id(UUID.randomUUID()),
                r.id(),
                r,
                new MetadonneesVersion(
                        new PeriodeValidite(r.validite().debut(), r.validite().fin()),
                        new PeriodeConnaissance(now, null),
                        new Id(actorId),
                        reason,
                        operation
                )
        );
        relationHierarchiqueGeographiqueVersionOutputPort.save(version);
    }

    @Override
    public Id creerRattachementAdministratif(CreerRattachementAdministratifCmd cmd) {
        ModelValidation.requiredId(cmd.etablissementId(), "L'etablissement");
        ModelValidation.requiredId(cmd.structureAdministrativeId(), "La structure administrative");

        PeriodeValidite validite = new PeriodeValidite(cmd.debut(), cmd.fin());
        RattachementAdministratif rattachement = new RattachementAdministratif(
                new Id(UUID.randomUUID()), cmd.etablissementId(), cmd.structureAdministrativeId(), validite
        );
        rattachementAdministratifOutputPort.save(rattachement);
        saveAdministratifVersion(rattachement, cmd.actorId(), cmd.reason(), cmd.operation());
        return rattachement.id();
    }

    @Override
    public Id creerRattachementAdministratifGroupe(CreerRattachementAdministratifGroupeCmd cmd) {
        ModelValidation.requiredId(cmd.groupeScolaireId(), "Le groupe scolaire");
        ModelValidation.requiredId(cmd.structureAdministrativeId(), "La structure administrative");

        PeriodeValidite validite = new PeriodeValidite(cmd.debut(), cmd.fin());
        RattachementAdministratifGroupe rattachement = new RattachementAdministratifGroupe(
                new Id(UUID.randomUUID()), cmd.groupeScolaireId(), cmd.structureAdministrativeId(), validite
        );
        rattachementAdministratifGroupeOutputPort.save(rattachement);
        saveAdministratifGroupeVersion(rattachement, cmd.actorId(), cmd.reason(), cmd.operation());
        return rattachement.id();
    }

    @Override
    public Id creerRattachementGroupe(CreerRattachementGroupeCmd cmd) {
        ModelValidation.requiredId(cmd.etablissementId(), "L'etablissement");
        ModelValidation.requiredId(cmd.groupeScolaireId(), "Le groupe scolaire");

        PeriodeValidite validite = new PeriodeValidite(cmd.debut(), cmd.fin());
        RattachementGroupe rattachement = new RattachementGroupe(
                new Id(UUID.randomUUID()), cmd.etablissementId(), cmd.groupeScolaireId(), validite
        );
        rattachementGroupeOutputPort.save(rattachement);
        saveGroupeVersion(rattachement, cmd.actorId(), cmd.reason(), cmd.operation());
        return rattachement.id();
    }

    @Override
    public Id creerRattachementGeographiqueEtablissement(CreerRattachementGeographiqueEtablissementCmd cmd) {
        ModelValidation.requiredId(cmd.etablissementId(), "L'etablissement");
        ModelValidation.requiredId(cmd.communeId(), "La commune");

        PeriodeValidite validite = new PeriodeValidite(cmd.debut(), cmd.fin());
        RattachementGeographiqueEtablissement rattachement = new RattachementGeographiqueEtablissement(
                new Id(UUID.randomUUID()), cmd.etablissementId(), cmd.communeId(), validite
        );
        rattachementGeographiqueEtablissementOutputPort.save(rattachement);
        saveGeographiqueVersion(rattachement, cmd.actorId(), cmd.reason(), cmd.operation());
        return rattachement.id();
    }

    @Override
    public Id creerRelationHierarchiqueGeographique(CreerRelationHierarchiqueGeographiqueCmd cmd) {
        ModelValidation.requiredId(cmd.uniteParentId(), "L'unite parent");
        ModelValidation.requiredId(cmd.uniteEnfantId(), "L'unite enfant");

        if (cmd.uniteParentId().equals(cmd.uniteEnfantId())) {
            throw new IllegalArgumentException("L'unite parent et l'unite enfant doivent etre differentes");
        }

        PeriodeValidite validite = new PeriodeValidite(cmd.debut(), cmd.fin());
        RelationHierarchiqueGeographique relation = new RelationHierarchiqueGeographique(
                new Id(UUID.randomUUID()), cmd.uniteParentId(), cmd.uniteEnfantId(), validite
        );
        relationHierarchiqueGeographiqueOutputPort.save(relation);
        saveRelationVersion(relation, cmd.actorId(), cmd.reason(), cmd.operation());
        return relation.id();
    }

    @Override
    public void supprimerRattachement(SupprimerRattachementCmd cmd) {
        if (rattachementAdministratifOutputPort.existsById(cmd.id())) {
            rattachementAdministratifOutputPort.deleteById(cmd.id());
            return;
        }
        if (rattachementAdministratifGroupeOutputPort.existsById(cmd.id())) {
            rattachementAdministratifGroupeOutputPort.deleteById(cmd.id());
            return;
        }
        if (rattachementGroupeOutputPort.existsById(cmd.id())) {
            rattachementGroupeOutputPort.deleteById(cmd.id());
            return;
        }
        if (rattachementGeographiqueEtablissementOutputPort.existsById(cmd.id())) {
            rattachementGeographiqueEtablissementOutputPort.deleteById(cmd.id());
            return;
        }
        if (relationHierarchiqueGeographiqueOutputPort.existsById(cmd.id())) {
            relationHierarchiqueGeographiqueOutputPort.deleteById(cmd.id());
            return;
        }
        throw new IllegalArgumentException("Rattachement introuvable : " + cmd.id());
    }

    @Override
    public List<RattachementAdministratifDto> listerRattachementsAdministratifsParEtablissement(Id etablissementId) {
        return rattachementAdministratifOutputPort.findByEtablissementId(etablissementId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<RattachementAdministratifDto> listerRattachementsAdministratifsParStructure(Id structureAdministrativeId) {
        return rattachementAdministratifOutputPort.findByStructureAdministrativeId(structureAdministrativeId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<RattachementAdministratifGroupeDto> listerRattachementsAdministratifsGroupeParGroupeScolaire(Id groupeScolaireId) {
        return rattachementAdministratifGroupeOutputPort.findByGroupeScolaireId(groupeScolaireId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<RattachementGroupeDto> listerRattachementsGroupesParEtablissement(Id etablissementId) {
        return rattachementGroupeOutputPort.findByEtablissementId(etablissementId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<RattachementGroupeDto> listerRattachementsGroupesParGroupeScolaire(Id groupeScolaireId) {
        return rattachementGroupeOutputPort.findByGroupeScolaireId(groupeScolaireId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<RattachementGeographiqueEtablissementDto> listerRattachementsGeographiquesParEtablissement(Id etablissementId) {
        return rattachementGeographiqueEtablissementOutputPort.findByEtablissementId(etablissementId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<RattachementGeographiqueEtablissementDto> listerRattachementsGeographiquesParCommune(Id communeId) {
        return rattachementGeographiqueEtablissementOutputPort.findByCommuneId(communeId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<RelationHierarchiqueGeographiqueDto> listerRelationsHierarchiquesParParent(Id uniteParentId) {
        return relationHierarchiqueGeographiqueOutputPort.findByUniteParentId(uniteParentId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<RelationHierarchiqueGeographiqueDto> listerRelationsHierarchiquesParEnfant(Id uniteEnfantId) {
        return relationHierarchiqueGeographiqueOutputPort.findByUniteEnfantId(uniteEnfantId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    private RattachementAdministratifDto toDto(RattachementAdministratif r) {
        return new RattachementAdministratifDto(r.id(), r.etablissementId(), r.structureAdministrativeId(),
                r.validite().debut(), r.validite().fin());
    }

    private RattachementAdministratifGroupeDto toDto(RattachementAdministratifGroupe r) {
        return new RattachementAdministratifGroupeDto(r.id(), r.groupeScolaireId(), r.structureAdministrativeId(),
                r.validite().debut(), r.validite().fin());
    }

    private RattachementGroupeDto toDto(RattachementGroupe r) {
        return new RattachementGroupeDto(r.id(), r.etablissementId(), r.groupeScolaireId(),
                r.validite().debut(), r.validite().fin());
    }

    private RattachementGeographiqueEtablissementDto toDto(RattachementGeographiqueEtablissement r) {
        return new RattachementGeographiqueEtablissementDto(r.id(), r.etablissementId(), r.communeId(),
                r.validite().debut(), r.validite().fin());
    }

    private RelationHierarchiqueGeographiqueDto toDto(RelationHierarchiqueGeographique r) {
        return new RelationHierarchiqueGeographiqueDto(r.id(), r.uniteParentId(), r.uniteEnfantId(),
                r.validite().debut(), r.validite().fin());
    }
}
