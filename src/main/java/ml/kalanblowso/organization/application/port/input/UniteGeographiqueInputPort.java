package ml.kalanblowso.organization.application.port.input;

import ml.kalanblowso.organization.application.usecases.UniteGeographiqueUseCase;
import ml.kalanblowso.organization.application.command.CreerUniteGeographiqueCmd;
import ml.kalanblowso.organization.application.command.ModifierUniteGeographiqueCmd;
import ml.kalanblowso.organization.application.command.ChangerStatutUniteGeographiqueCmd;
import ml.kalanblowso.organization.domain.dto.UniteGeographiqueDto;
import ml.kalanblowso.organization.domain.model.ModelValidation;
import ml.kalanblowso.organization.domain.model.StatutUniteGeographique;
import ml.kalanblowso.organization.domain.model.UniteGeographique;
import ml.kalanblowso.organization.domain.model.UniteGeographiqueVersion;
import ml.kalanblowso.organization.domain.model.MetadonneesVersion;
import ml.kalanblowso.organization.domain.model.PeriodeConnaissance;
import ml.kalanblowso.organization.domain.model.PeriodeValidite;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.domain.vo.PageRequest;
import ml.kalanblowso.organization.domain.vo.PageResult;
import ml.kalanblowso.organization.application.port.output.UniteGeographiqueOutputPort;
import ml.kalanblowso.organization.application.port.output.UniteGeographiqueVersionOutputPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Transactional
@Service
public class UniteGeographiqueInputPort implements UniteGeographiqueUseCase {

    public static final String UNITE_GEOGRAPHIQUE_INTROUVABLE = "Unite geographique introuvable : ";
    private final UniteGeographiqueOutputPort uniteGeographiqueOutputPort;
    private final UniteGeographiqueVersionOutputPort uniteGeographiqueVersionOutputPort;

    public UniteGeographiqueInputPort(UniteGeographiqueOutputPort uniteGeographiqueOutputPort,
                                      UniteGeographiqueVersionOutputPort uniteGeographiqueVersionOutputPort) {
        this.uniteGeographiqueOutputPort = uniteGeographiqueOutputPort;
        this.uniteGeographiqueVersionOutputPort = uniteGeographiqueVersionOutputPort;
    }

    private void saveVersion(UniteGeographique unite, UUID actorId, String reason, String operation) {
        Instant now = Instant.now();
        UniteGeographiqueVersion version = new UniteGeographiqueVersion(
                new Id(UUID.randomUUID()),
                unite.id(),
                unite,
                new MetadonneesVersion(
                        new PeriodeValidite(java.time.LocalDate.now(ZoneId.systemDefault()), null),
                        new PeriodeConnaissance(now, null),
                        new Id(actorId),
                        reason,
                        operation
                )
        );
        uniteGeographiqueVersionOutputPort.save(version);
    }

    @Override
    public Id creerUniteGeographique(CreerUniteGeographiqueCmd cmd) {
        ModelValidation.requiredId(cmd.typeUniteGeographiqueId(), "Le type d'unite geographique");

        UniteGeographique unite = new UniteGeographique(
                new Id(UUID.randomUUID()),
                cmd.code(),
                cmd.nom(),
                cmd.typeUniteGeographiqueId(),
                cmd.statut()
        );
        uniteGeographiqueOutputPort.save(unite);
        saveVersion(unite, cmd.actorId(), cmd.reason(), cmd.operation());
        return unite.id();
    }

    @Override
    public void modifierUniteGeographique(ModifierUniteGeographiqueCmd cmd) {
        UniteGeographique existant = uniteGeographiqueOutputPort.findById(cmd.id())
                .orElseThrow(() -> new IllegalArgumentException(UNITE_GEOGRAPHIQUE_INTROUVABLE + cmd.id()));

        UniteGeographique modifie = new UniteGeographique(
                existant.id(),
                cmd.code(),
                cmd.nom(),
                cmd.typeUniteGeographiqueId(),
                cmd.statut()
        );
        uniteGeographiqueOutputPort.save(modifie);
        saveVersion(modifie, cmd.actorId(), cmd.reason(), cmd.operation());
    }

    @Override
    public void supprimerUniteGeographique(Id id) {
        if (!uniteGeographiqueOutputPort.existsById(id)) {
            throw new IllegalArgumentException(UNITE_GEOGRAPHIQUE_INTROUVABLE + id);
        }
        uniteGeographiqueOutputPort.deleteById(id);
    }

    @Override
    public void changerStatutUniteGeographique(ChangerStatutUniteGeographiqueCmd cmd) {
        UniteGeographique existant = uniteGeographiqueOutputPort.findById(cmd.id())
                .orElseThrow(() -> new IllegalArgumentException(UNITE_GEOGRAPHIQUE_INTROUVABLE + cmd.id()));

        UniteGeographique modifie = new UniteGeographique(
                existant.id(),
                existant.code(),
                existant.nom(),
                existant.typeUniteGeographiqueId(),
                cmd.statut()
        );
        uniteGeographiqueOutputPort.save(modifie);
        saveVersion(modifie, cmd.actorId(), cmd.reason(), cmd.operation());
    }

    @Override
    public UniteGeographiqueDto getUniteGeographiqueParId(Id id) {
        return uniteGeographiqueOutputPort.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new IllegalArgumentException(UNITE_GEOGRAPHIQUE_INTROUVABLE + id));
    }

    @Override
    public UniteGeographiqueDto getUniteGeographiqueParCode(String code) {
        return uniteGeographiqueOutputPort.findByCode(code)
                .map(this::toDto)
                .orElseThrow(() -> new IllegalArgumentException(UNITE_GEOGRAPHIQUE_INTROUVABLE+" avec le code : " + code));
    }

    @Override
    public PageResult<UniteGeographiqueDto> listerUnitesGeographiques(PageRequest pageRequest) {
        var page = uniteGeographiqueOutputPort.findAll(pageRequest);
        return PageResult.of(
                page.getContent().stream().map(this::toDto).toList(),
                page.getTotal(),
                page.getPage(),
                page.getSize()
        );
    }

    @Override
    public List<UniteGeographiqueDto> listerUnitesGeographiquesParType(Id typeUniteGeographiqueId) {
        return uniteGeographiqueOutputPort.findByTypeUniteGeographiqueId(typeUniteGeographiqueId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public List<UniteGeographiqueDto> listerUnitesGeographiquesParStatut(String statut) {
        StatutUniteGeographique s = StatutUniteGeographique.valueOf(statut);
        return uniteGeographiqueOutputPort.findByStatut(s).stream()
                .map(this::toDto)
                .toList();
    }

    private UniteGeographiqueDto toDto(UniteGeographique u) {
        return new UniteGeographiqueDto(
                u.id(), u.code(), u.nom(), u.typeUniteGeographiqueId(), u.statut()
        );
    }
}
