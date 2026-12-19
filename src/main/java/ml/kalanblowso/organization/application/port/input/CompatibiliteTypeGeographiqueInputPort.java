package ml.kalanblowso.organization.application.port.input;

import ml.kalanblowso.organization.application.usecases.CompatibiliteTypeGeographiqueUseCase;
import ml.kalanblowso.organization.application.command.CreerCompatibiliteTypeGeographiqueCmd;
import ml.kalanblowso.organization.application.command.SupprimerCompatibiliteTypeGeographiqueCmd;
import ml.kalanblowso.organization.domain.model.CompatibiliteTypeGeographique;
import ml.kalanblowso.organization.domain.model.CompatibiliteTypeGeographiqueVersion;
import ml.kalanblowso.organization.domain.model.MetadonneesVersion;
import ml.kalanblowso.organization.domain.model.ModelValidation;
import ml.kalanblowso.organization.domain.model.PeriodeConnaissance;
import ml.kalanblowso.organization.domain.model.PeriodeValidite;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.application.port.output.CompatibiliteTypeGeographiqueOutputPort;
import ml.kalanblowso.organization.application.port.output.CompatibiliteTypeGeographiqueVersionOutputPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static java.time.LocalDate.now;

@Transactional
@Service
public class CompatibiliteTypeGeographiqueInputPort implements CompatibiliteTypeGeographiqueUseCase {

    private final CompatibiliteTypeGeographiqueOutputPort compatibiliteOutputPort;
    private final CompatibiliteTypeGeographiqueVersionOutputPort compatibiliteVersionOutputPort;

    public CompatibiliteTypeGeographiqueInputPort(CompatibiliteTypeGeographiqueOutputPort compatibiliteOutputPort,
                                                  CompatibiliteTypeGeographiqueVersionOutputPort compatibiliteVersionOutputPort) {
        this.compatibiliteOutputPort = compatibiliteOutputPort;
        this.compatibiliteVersionOutputPort = compatibiliteVersionOutputPort;
    }

    private void saveVersion(CompatibiliteTypeGeographique compatibilite, UUID actorId, String reason, String operation) {
        Instant now = Instant.now();
        CompatibiliteTypeGeographiqueVersion version = new CompatibiliteTypeGeographiqueVersion(
                new Id(UUID.randomUUID()),
                compatibilite.id(),
                compatibilite,
                new MetadonneesVersion(
                        new PeriodeValidite(now(), null),
                        new PeriodeConnaissance(now, null),
                        new Id(actorId),
                        reason,
                        operation
                )
        );
        compatibiliteVersionOutputPort.save(version);
    }

    @Override
    public Id creerCompatibilite(CreerCompatibiliteTypeGeographiqueCmd cmd) {
        ModelValidation.requiredId(cmd.typeParentId(), "Le type parent");
        ModelValidation.requiredId(cmd.typeEnfantId(), "Le type enfant");

        if (cmd.typeParentId().equals(cmd.typeEnfantId())) {
            throw new IllegalArgumentException("Un type geographique ne peut pas etre son propre parent");
        }

        CompatibiliteTypeGeographique compatibilite = new CompatibiliteTypeGeographique(
                new Id(UUID.randomUUID()), cmd.typeParentId(), cmd.typeEnfantId(), cmd.statut()
        );
        compatibiliteOutputPort.save(compatibilite);
        saveVersion(compatibilite, cmd.actorId(), cmd.reason(), cmd.operation());
        return compatibilite.id();
    }

    @Override
    public void supprimerCompatibilite(SupprimerCompatibiliteTypeGeographiqueCmd cmd) {
        if (!compatibiliteOutputPort.existsById(cmd.id())) {
            throw new IllegalArgumentException("Compatibilite introuvable : " + cmd.id());
        }
        compatibiliteOutputPort.deleteById(cmd.id());
    }

    @Override
    public boolean estCompatible(Id typeParentId, Id typeEnfantId) {
        return compatibiliteOutputPort.findByTypeParentId(typeParentId).stream()
                .anyMatch(c -> c.typeEnfantId().equals(typeEnfantId));
    }

    @Override
    public List<Id> listerTypesParents(Id typeEnfantId) {
        return compatibiliteOutputPort.findByTypeEnfantId(typeEnfantId).stream()
                .map(CompatibiliteTypeGeographique::typeParentId)
                .collect(Collectors.toList());
    }

    @Override
    public List<Id> listerTypesEnfants(Id typeParentId) {
        return compatibiliteOutputPort.findByTypeParentId(typeParentId).stream()
                .map(CompatibiliteTypeGeographique::typeEnfantId)
                .collect(Collectors.toList());
    }
}
