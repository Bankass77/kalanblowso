package ml.kalanblowso.organization.application.port.input;

import ml.kalanblowso.organization.application.usecases.StructureAdministrativeUseCase;
import ml.kalanblowso.organization.application.command.CreerStructureAdministrativeCmd;
import ml.kalanblowso.organization.application.command.ModifierStructureAdministrativeCmd;
import ml.kalanblowso.organization.application.command.ChangerStatutStructureAdministrativeCmd;
import ml.kalanblowso.organization.domain.dto.StructureAdministrativeDto;
import ml.kalanblowso.organization.domain.model.ModelValidation;
import ml.kalanblowso.organization.domain.model.StatutStructureAdministrative;
import ml.kalanblowso.organization.domain.model.StructureAdministrative;
import ml.kalanblowso.organization.domain.model.StructureAdministrativeVersion;
import ml.kalanblowso.organization.domain.model.MetadonneesVersion;
import ml.kalanblowso.organization.domain.model.PeriodeConnaissance;
import ml.kalanblowso.organization.domain.model.PeriodeValidite;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.domain.vo.PageRequest;
import ml.kalanblowso.organization.domain.vo.PageResult;
import ml.kalanblowso.organization.application.port.output.StructureAdministrativeOutputPort;
import ml.kalanblowso.organization.application.port.output.StructureAdministrativeVersionOutputPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Transactional
@Service
public class StructureAdministrativeInputPort implements StructureAdministrativeUseCase {

    public static final String STRUCTURE_ADMINISTRATIVE_INTROUVABLE = "Structure administrative introuvable : ";
    private final StructureAdministrativeOutputPort structureAdministrativeOutputPort;
    private final StructureAdministrativeVersionOutputPort structureAdministrativeVersionOutputPort;

    public StructureAdministrativeInputPort(StructureAdministrativeOutputPort structureAdministrativeOutputPort,
                                            StructureAdministrativeVersionOutputPort structureAdministrativeVersionOutputPort) {
        this.structureAdministrativeOutputPort = structureAdministrativeOutputPort;
        this.structureAdministrativeVersionOutputPort = structureAdministrativeVersionOutputPort;
    }

    private void saveVersion(StructureAdministrative structure, UUID actorId, String reason, String operation) {
        Instant now = Instant.now();
        StructureAdministrativeVersion version = new StructureAdministrativeVersion(
                new Id(UUID.randomUUID()),
                structure.id(),
                structure,
                new MetadonneesVersion(
                        new PeriodeValidite(java.time.LocalDate.now(ZoneId.systemDefault()), null),
                        new PeriodeConnaissance(now, null),
                        new Id(actorId),
                        reason,
                        operation
                )
        );
        structureAdministrativeVersionOutputPort.save(version);
    }

    @Override
    public Id creerStructureAdministrative(CreerStructureAdministrativeCmd cmd) {
        ModelValidation.requiredId(cmd.typeStructureAdministrativeId(), "Le type de structure");

        StructureAdministrative structure = new StructureAdministrative(
                new Id(UUID.randomUUID()),
                cmd.code(),
                cmd.nom(),
                cmd.typeStructureAdministrativeId(),
                cmd.statut()
        );
        structureAdministrativeOutputPort.save(structure);
        saveVersion(structure, cmd.actorId(), cmd.reason(), cmd.operation());
        return structure.id();
    }

    @Override
    public void modifierStructureAdministrative(ModifierStructureAdministrativeCmd cmd) {
        StructureAdministrative existant = structureAdministrativeOutputPort.findById(cmd.id())
                .orElseThrow(() -> new IllegalArgumentException(STRUCTURE_ADMINISTRATIVE_INTROUVABLE + cmd.id()));

        StructureAdministrative modifie = new StructureAdministrative(
                existant.id(),
                cmd.code(),
                cmd.nom(),
                cmd.typeStructureAdministrativeId(),
                cmd.statut()
        );
        structureAdministrativeOutputPort.save(modifie);
        saveVersion(modifie, cmd.actorId(), cmd.reason(), cmd.operation());
    }

    @Override
    public void supprimerStructureAdministrative(Id id) {
        if (!structureAdministrativeOutputPort.existsById(id)) {
            throw new IllegalArgumentException(STRUCTURE_ADMINISTRATIVE_INTROUVABLE + id);
        }
        structureAdministrativeOutputPort.deleteById(id);
    }

    @Override
    public void changerStatutStructureAdministrative(ChangerStatutStructureAdministrativeCmd cmd) {
        StructureAdministrative existant = structureAdministrativeOutputPort.findById(cmd.id())
                .orElseThrow(() -> new IllegalArgumentException(STRUCTURE_ADMINISTRATIVE_INTROUVABLE + cmd.id()));

        StructureAdministrative modifie = new StructureAdministrative(
                existant.id(),
                existant.code(),
                existant.nom(),
                existant.typeStructureAdministrativeId(),
                cmd.statut()
        );
        structureAdministrativeOutputPort.save(modifie);
        saveVersion(modifie, cmd.actorId(), cmd.reason(), cmd.operation());
    }

    @Override
    public StructureAdministrativeDto getStructureAdministrativeParId(Id id) {
        return structureAdministrativeOutputPort.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new IllegalArgumentException(STRUCTURE_ADMINISTRATIVE_INTROUVABLE + id));
    }

    @Override
    public StructureAdministrativeDto getStructureAdministrativeParCode(String code) {
        return structureAdministrativeOutputPort.findByCode(code)
                .map(this::toDto)
                .orElseThrow(() -> new IllegalArgumentException("Structure administrative introuvable avec le code : " + code));
    }

    @Override
    public PageResult<StructureAdministrativeDto> listerStructuresAdministratives(PageRequest pageRequest) {
        var page = structureAdministrativeOutputPort.findAll(pageRequest);
        return PageResult.of(
                page.getContent().stream().map(this::toDto).toList(),
                page.getTotal(),
                page.getPage(),
                page.getSize()
        );
    }

    @Override
    public List<StructureAdministrativeDto> listerStructuresAdministrativesParStatut(String statut) {
        StatutStructureAdministrative s = StatutStructureAdministrative.valueOf(statut);
        return structureAdministrativeOutputPort.findByStatut(s).stream()
                .map(this::toDto)
                .toList();
    }

    private StructureAdministrativeDto toDto(StructureAdministrative s) {
        return new StructureAdministrativeDto(
                s.id(), s.code(), s.nom(), s.typeStructureAdministrativeId(), s.statut()
        );
    }
}
