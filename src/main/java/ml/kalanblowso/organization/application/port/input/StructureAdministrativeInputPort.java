package ml.kalanblowso.organization.application.port.input;

import ml.kalanblowso.organization.application.usecases.StructureAdministrativeUseCase;
import ml.kalanblowso.organization.application.command.CreerStructureAdministrativeCmd;
import ml.kalanblowso.organization.application.command.ModifierStructureAdministrativeCmd;
import ml.kalanblowso.organization.application.command.ChangerStatutStructureAdministrativeCmd;
import ml.kalanblowso.organization.domain.dto.StructureAdministrativeDto;
import ml.kalanblowso.organization.domain.model.ModelValidation;
import ml.kalanblowso.organization.domain.model.StatutStructureAdministrative;
import ml.kalanblowso.organization.domain.model.StructureAdministrative;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.application.port.output.StructureAdministrativeOutputPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Transactional
@Service
public class StructureAdministrativeInputPort implements StructureAdministrativeUseCase {

    private final StructureAdministrativeOutputPort structureAdministrativeOutputPort;

    public StructureAdministrativeInputPort(StructureAdministrativeOutputPort structureAdministrativeOutputPort) {
        this.structureAdministrativeOutputPort = structureAdministrativeOutputPort;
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
        return structure.id();
    }

    @Override
    public void modifierStructureAdministrative(ModifierStructureAdministrativeCmd cmd) {
        StructureAdministrative existant = structureAdministrativeOutputPort.findById(cmd.id())
                .orElseThrow(() -> new IllegalArgumentException("Structure administrative introuvable : " + cmd.id()));

        StructureAdministrative modifie = new StructureAdministrative(
                existant.id(),
                cmd.code(),
                cmd.nom(),
                cmd.typeStructureAdministrativeId(),
                cmd.statut()
        );
        structureAdministrativeOutputPort.save(modifie);
    }

    @Override
    public void supprimerStructureAdministrative(Id id) {
        if (!structureAdministrativeOutputPort.existsById(id)) {
            throw new IllegalArgumentException("Structure administrative introuvable : " + id);
        }
        structureAdministrativeOutputPort.deleteById(id);
    }

    @Override
    public void changerStatutStructureAdministrative(ChangerStatutStructureAdministrativeCmd cmd) {
        StructureAdministrative existant = structureAdministrativeOutputPort.findById(cmd.id())
                .orElseThrow(() -> new IllegalArgumentException("Structure administrative introuvable : " + cmd.id()));

        StructureAdministrative modifie = new StructureAdministrative(
                existant.id(),
                existant.code(),
                existant.nom(),
                existant.typeStructureAdministrativeId(),
                cmd.statut()
        );
        structureAdministrativeOutputPort.save(modifie);
    }

    @Override
    public StructureAdministrativeDto getStructureAdministrativeParId(Id id) {
        return structureAdministrativeOutputPort.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new IllegalArgumentException("Structure administrative introuvable : " + id));
    }

    @Override
    public StructureAdministrativeDto getStructureAdministrativeParCode(String code) {
        return structureAdministrativeOutputPort.findByCode(code)
                .map(this::toDto)
                .orElseThrow(() -> new IllegalArgumentException("Structure administrative introuvable avec le code : " + code));
    }

    @Override
    public List<StructureAdministrativeDto> listerStructuresAdministratives() {
        return structureAdministrativeOutputPort.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<StructureAdministrativeDto> listerStructuresAdministrativesParStatut(String statut) {
        StatutStructureAdministrative s = StatutStructureAdministrative.valueOf(statut);
        return structureAdministrativeOutputPort.findByStatut(s).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    private StructureAdministrativeDto toDto(StructureAdministrative s) {
        return new StructureAdministrativeDto(
                s.id(), s.code(), s.nom(), s.typeStructureAdministrativeId(), s.statut()
        );
    }
}
