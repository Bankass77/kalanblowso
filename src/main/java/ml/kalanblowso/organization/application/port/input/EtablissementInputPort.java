package ml.kalanblowso.organization.application.port.input;

import ml.kalanblowso.organization.application.usecases.EtablissementUseCase;
import ml.kalanblowso.organization.application.command.CreerEtablissementCmd;
import ml.kalanblowso.organization.application.command.ModifierEtablissementCmd;
import ml.kalanblowso.organization.application.command.ChangerStatutEtablissementCmd;
import ml.kalanblowso.organization.domain.dto.EtablissementDto;
import ml.kalanblowso.organization.domain.model.Etablissement;
import ml.kalanblowso.organization.domain.model.EtablissementVersion;
import ml.kalanblowso.organization.domain.model.MetadonneesVersion;
import ml.kalanblowso.organization.domain.model.ModelValidation;
import ml.kalanblowso.organization.domain.model.PeriodeConnaissance;
import ml.kalanblowso.organization.domain.model.PeriodeValidite;
import ml.kalanblowso.organization.domain.model.StatutEtablissement;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.domain.vo.PageRequest;
import ml.kalanblowso.organization.domain.vo.PageResult;
import ml.kalanblowso.organization.application.port.output.EtablissementOutputPort;
import ml.kalanblowso.organization.application.port.output.EtablissementVersionOutputPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Transactional
@Service
public class EtablissementInputPort implements EtablissementUseCase {

    public static final String ETABLISSEMENT_INTROUVABLE = "Etablissement introuvable : ";
    private final EtablissementOutputPort etablissementOutputPort;
    private final EtablissementVersionOutputPort etablissementVersionOutputPort;

    public EtablissementInputPort(EtablissementOutputPort etablissementOutputPort,
                                  EtablissementVersionOutputPort etablissementVersionOutputPort) {
        this.etablissementOutputPort = etablissementOutputPort;
        this.etablissementVersionOutputPort = etablissementVersionOutputPort;
    }

    private void saveVersion(Etablissement etablissement, UUID actorId, String reason, String operation) {
        Instant now = Instant.now();
        EtablissementVersion version = new EtablissementVersion(
                new Id(UUID.randomUUID()),
                etablissement.id(),
                etablissement,
                new MetadonneesVersion(
                        new PeriodeValidite(java.time.LocalDate.now(ZoneId.systemDefault()), null),
                        new PeriodeConnaissance(now, null),
                        new Id(actorId),
                        reason,
                        operation
                )
        );
        etablissementVersionOutputPort.save(version);
    }

    @Override
    public Id creerEtablissement(CreerEtablissementCmd cmd) {
        ModelValidation.requiredId(cmd.typeEtablissementId(), "Le type d'etablissement");
        ModelValidation.requiredId(cmd.statutJuridiqueId(), "Le statut juridique");

        Etablissement etablissement = new Etablissement(
                new Id(UUID.randomUUID()),
                cmd.code(),
                cmd.nomOfficiel(),
                cmd.nomUsuel(),
                cmd.adresse(),
                cmd.latitude(),
                cmd.longitude(),
                cmd.typeEtablissementId(),
                cmd.statutJuridiqueId(),
                cmd.statut()
        );
        etablissementOutputPort.save(etablissement);
        saveVersion(etablissement, cmd.actorId(), cmd.reason(), cmd.operation());
        return etablissement.id();
    }

    @Override
    public void modifierEtablissement(ModifierEtablissementCmd cmd) {
        Etablissement existant = etablissementOutputPort.findById(cmd.id())
                .orElseThrow(() -> new IllegalArgumentException(ETABLISSEMENT_INTROUVABLE + cmd.id()));

        Etablissement modifie = new Etablissement(
                existant.id(),
                cmd.code(),
                cmd.nomOfficiel(),
                cmd.nomUsuel(),
                cmd.adresse(),
                cmd.latitude(),
                cmd.longitude(),
                cmd.typeEtablissementId(),
                cmd.statutJuridiqueId(),
                cmd.statut()
        );
        etablissementOutputPort.save(modifie);
        saveVersion(modifie, cmd.actorId(), cmd.reason(), cmd.operation());
    }

    @Override
    public void supprimerEtablissement(Id id) {
        if (!etablissementOutputPort.existsById(id)) {
            throw new IllegalArgumentException(EtablissementInputPort.ETABLISSEMENT_INTROUVABLE + id);
        }
        etablissementOutputPort.deleteById(id);
    }

    @Override
    public void changerStatutEtablissement(ChangerStatutEtablissementCmd cmd) {
        Etablissement existant = etablissementOutputPort.findById(cmd.id())
                .orElseThrow(() -> new IllegalArgumentException(ETABLISSEMENT_INTROUVABLE + cmd.id()));

        Etablissement modifie = new Etablissement(
                existant.id(),
                existant.code(),
                existant.nomOfficiel(),
                existant.nomUsuel(),
                existant.adresse(),
                existant.latitude(),
                existant.longitude(),
                existant.typeEtablissementId(),
                existant.statutJuridiqueId(),
                cmd.statut()
        );
        etablissementOutputPort.save(modifie);
        saveVersion(modifie, cmd.actorId(), cmd.reason(), cmd.operation());
    }

    @Override
    public EtablissementDto getEtablissementParId(Id id) {
        return etablissementOutputPort.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new IllegalArgumentException(ETABLISSEMENT_INTROUVABLE + id));
    }

    @Override
    public EtablissementDto getEtablissementParCode(String code) {
        return etablissementOutputPort.findByCode(code)
                .map(this::toDto)
                .orElseThrow(() -> new IllegalArgumentException(ETABLISSEMENT_INTROUVABLE+  " avec le code : " + code));
    }

    @Override
    public PageResult<EtablissementDto> listerEtablissements(PageRequest pageRequest) {
        var page = etablissementOutputPort.findAll(pageRequest);
        return PageResult.of(
                page.getContent().stream().map(this::toDto).toList(),
                page.getTotal(),
                page.getPage(),
                page.getSize()
        );
    }

    @Override
    public List<EtablissementDto> listerEtablissementsParStatut(String statut) {
        StatutEtablissement s = StatutEtablissement.valueOf(statut);
        return etablissementOutputPort.findByStatut(s).stream()
                .map(this::toDto)
                .toList();
    }

    private EtablissementDto toDto(Etablissement e) {
        return new EtablissementDto(
                e.id(), e.code(), e.nomOfficiel(), e.nomUsuel(),
                e.adresse(), e.latitude(), e.longitude(),
                e.typeEtablissementId(), e.statutJuridiqueId(), e.statut()
        );
    }
}
