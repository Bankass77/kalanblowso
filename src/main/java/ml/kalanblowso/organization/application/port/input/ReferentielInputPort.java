package ml.kalanblowso.organization.application.port.input;

import ml.kalanblowso.organization.application.usecases.ReferentielUseCase;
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
import ml.kalanblowso.organization.domain.model.StatutJuridique;
import ml.kalanblowso.organization.domain.model.StatutJuridiqueVersion;
import ml.kalanblowso.organization.domain.model.StatutReference;
import ml.kalanblowso.organization.domain.model.TypeEtablissement;
import ml.kalanblowso.organization.domain.model.TypeEtablissementVersion;
import ml.kalanblowso.organization.domain.model.TypeStructureAdministrative;
import ml.kalanblowso.organization.domain.model.TypeStructureAdministrativeVersion;
import ml.kalanblowso.organization.domain.model.TypeUniteGeographique;
import ml.kalanblowso.organization.domain.model.TypeUniteGeographiqueVersion;
import ml.kalanblowso.organization.domain.model.MetadonneesVersion;
import ml.kalanblowso.organization.domain.model.PeriodeConnaissance;
import ml.kalanblowso.organization.domain.model.PeriodeValidite;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.domain.vo.PageRequest;
import ml.kalanblowso.organization.domain.vo.PageResult;
import ml.kalanblowso.organization.application.port.output.TypeEtablissementOutputPort;
import ml.kalanblowso.organization.application.port.output.TypeStructureAdministrativeOutputPort;
import ml.kalanblowso.organization.application.port.output.TypeUniteGeographiqueOutputPort;
import ml.kalanblowso.organization.application.port.output.StatutJuridiqueOutputPort;
import ml.kalanblowso.organization.application.port.output.TypeEtablissementVersionOutputPort;
import ml.kalanblowso.organization.application.port.output.TypeStructureAdministrativeVersionOutputPort;
import ml.kalanblowso.organization.application.port.output.TypeUniteGeographiqueVersionOutputPort;
import ml.kalanblowso.organization.application.port.output.StatutJuridiqueVersionOutputPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneId;
import java.util.UUID;

@Transactional
@Service
public class ReferentielInputPort implements ReferentielUseCase {

    public static final String TYPE_ETABLISSEMENT = "TYPE_ETABLISSEMENT";
    public static final String STATUT_JURIDIQUE = "STATUT_JURIDIQUE";
    public static final String TYPE_STRUCTURE_ADMINISTRATIVE = "TYPE_STRUCTURE_ADMINISTRATIVE";
    public static final String TYPE_UNITE_GEOGRAPHIQUE = "TYPE_UNITE_GEOGRAPHIQUE";
    private final TypeEtablissementOutputPort typeEtablissementOutputPort;
    private final TypeStructureAdministrativeOutputPort typeStructureAdministrativeOutputPort;
    private final TypeUniteGeographiqueOutputPort typeUniteGeographiqueOutputPort;
    private final StatutJuridiqueOutputPort statutJuridiqueOutputPort;
    private final TypeEtablissementVersionOutputPort typeEtablissementVersionOutputPort;
    private final TypeStructureAdministrativeVersionOutputPort typeStructureAdministrativeVersionOutputPort;
    private final TypeUniteGeographiqueVersionOutputPort typeUniteGeographiqueVersionOutputPort;
    private final StatutJuridiqueVersionOutputPort statutJuridiqueVersionOutputPort;

    public ReferentielInputPort(
            TypeEtablissementOutputPort typeEtablissementOutputPort,
            TypeStructureAdministrativeOutputPort typeStructureAdministrativeOutputPort,
            TypeUniteGeographiqueOutputPort typeUniteGeographiqueOutputPort,
            StatutJuridiqueOutputPort statutJuridiqueOutputPort,
            TypeEtablissementVersionOutputPort typeEtablissementVersionOutputPort,
            TypeStructureAdministrativeVersionOutputPort typeStructureAdministrativeVersionOutputPort,
            TypeUniteGeographiqueVersionOutputPort typeUniteGeographiqueVersionOutputPort,
            StatutJuridiqueVersionOutputPort statutJuridiqueVersionOutputPort) {
        this.typeEtablissementOutputPort = typeEtablissementOutputPort;
        this.typeStructureAdministrativeOutputPort = typeStructureAdministrativeOutputPort;
        this.typeUniteGeographiqueOutputPort = typeUniteGeographiqueOutputPort;
        this.statutJuridiqueOutputPort = statutJuridiqueOutputPort;
        this.typeEtablissementVersionOutputPort = typeEtablissementVersionOutputPort;
        this.typeStructureAdministrativeVersionOutputPort = typeStructureAdministrativeVersionOutputPort;
        this.typeUniteGeographiqueVersionOutputPort = typeUniteGeographiqueVersionOutputPort;
        this.statutJuridiqueVersionOutputPort = statutJuridiqueVersionOutputPort;
    }

    private void saveTypeEtablissementVersion(TypeEtablissement te, UUID actorId, String reason, String operation) {
        Instant now = Instant.now();
        TypeEtablissementVersion version = new TypeEtablissementVersion(
                new Id(UUID.randomUUID()),
                te.id(),
                te,
                new MetadonneesVersion(
                        new PeriodeValidite(java.time.LocalDate.now(ZoneId.systemDefault()), null),
                        new PeriodeConnaissance(now, null),
                        new Id(actorId),
                        reason,
                        operation
                )
        );
        typeEtablissementVersionOutputPort.save(version);
    }

    private void saveTypeStructureAdministrativeVersion(TypeStructureAdministrative tsa, UUID actorId, String reason, String operation) {
        Instant now = Instant.now();
        TypeStructureAdministrativeVersion version = new TypeStructureAdministrativeVersion(
                new Id(UUID.randomUUID()),
                tsa.id(),
                tsa,
                new MetadonneesVersion(
                        new PeriodeValidite(java.time.LocalDate.now(ZoneId.systemDefault()), null),
                        new PeriodeConnaissance(now, null),
                        new Id(actorId),
                        reason,
                        operation
                )
        );
        typeStructureAdministrativeVersionOutputPort.save(version);
    }

    private void saveTypeUniteGeographiqueVersion(TypeUniteGeographique tug, UUID actorId, String reason, String operation) {
        Instant now = Instant.now();
        TypeUniteGeographiqueVersion version = new TypeUniteGeographiqueVersion(
                new Id(UUID.randomUUID()),
                tug.id(),
                tug,
                new MetadonneesVersion(
                        new PeriodeValidite(java.time.LocalDate.now(ZoneId.systemDefault()), null),
                        new PeriodeConnaissance(now, null),
                        new Id(actorId),
                        reason,
                        operation
                )
        );
        typeUniteGeographiqueVersionOutputPort.save(version);
    }

    private void saveStatutJuridiqueVersion(StatutJuridique sj, UUID actorId, String reason, String operation) {
        Instant now = Instant.now();
        StatutJuridiqueVersion version = new StatutJuridiqueVersion(
                new Id(UUID.randomUUID()),
                sj.id(),
                sj,
                new MetadonneesVersion(
                        new PeriodeValidite(java.time.LocalDate.now(ZoneId.systemDefault()), null),
                        new PeriodeConnaissance(now, null),
                        new Id(actorId),
                        reason,
                        operation
                )
        );
        statutJuridiqueVersionOutputPort.save(version);
    }

    @Override
    public Id creerTypeEtablissement(CreerTypeEtablissementCmd cmd) {
        TypeEtablissement te = new TypeEtablissement(
                new Id(UUID.randomUUID()), cmd.code(), cmd.libelle(), cmd.description(), cmd.statut()
        );
        typeEtablissementOutputPort.save(te);
        saveTypeEtablissementVersion(te, cmd.actorId(), cmd.reason(), cmd.operation());
        return te.id();
    }

    @Override
    public void modifierTypeEtablissement(ModifierTypeEtablissementCmd cmd) {
        TypeEtablissement existant = typeEtablissementOutputPort.findById(cmd.id())
                .orElseThrow(() -> new IllegalArgumentException("Type d'etablissement introuvable : " + cmd.id()));
        TypeEtablissement modifie = new TypeEtablissement(
                existant.id(), cmd.code(), cmd.libelle(), cmd.description(), cmd.statut()
        );
        typeEtablissementOutputPort.save(modifie);
        saveTypeEtablissementVersion(modifie, cmd.actorId(), cmd.reason(), cmd.operation());
    }

    @Override
    public Id creerTypeStructureAdministrative(CreerTypeStructureAdministrativeCmd cmd) {
        TypeStructureAdministrative tsa = new TypeStructureAdministrative(
                new Id(UUID.randomUUID()), cmd.code(), cmd.libelle(), cmd.description(), cmd.statut()
        );
        typeStructureAdministrativeOutputPort.save(tsa);
        saveTypeStructureAdministrativeVersion(tsa, cmd.actorId(), cmd.reason(), cmd.operation());
        return tsa.id();
    }

    @Override
    public void modifierTypeStructureAdministrative(ModifierTypeStructureAdministrativeCmd cmd) {
        TypeStructureAdministrative existant = typeStructureAdministrativeOutputPort.findById(cmd.id())
                .orElseThrow(() -> new IllegalArgumentException("Type de structure administrative introuvable : " + cmd.id()));
        TypeStructureAdministrative modifie = new TypeStructureAdministrative(
                existant.id(), cmd.code(), cmd.libelle(), cmd.description(), cmd.statut()
        );
        typeStructureAdministrativeOutputPort.save(modifie);
        saveTypeStructureAdministrativeVersion(modifie, cmd.actorId(), cmd.reason(), cmd.operation());
    }

    @Override
    public Id creerTypeUniteGeographique(CreerTypeUniteGeographiqueCmd cmd) {
        TypeUniteGeographique tug = new TypeUniteGeographique(
                new Id(UUID.randomUUID()), cmd.code(), cmd.libelle(), cmd.description(), cmd.statut()
        );
        typeUniteGeographiqueOutputPort.save(tug);
        saveTypeUniteGeographiqueVersion(tug, cmd.actorId(), cmd.reason(), cmd.operation());
        return tug.id();
    }

    @Override
    public void modifierTypeUniteGeographique(ModifierTypeUniteGeographiqueCmd cmd) {
        TypeUniteGeographique existant = typeUniteGeographiqueOutputPort.findById(cmd.id())
                .orElseThrow(() -> new IllegalArgumentException("Type d'unite geographique introuvable : " + cmd.id()));
        TypeUniteGeographique modifie = new TypeUniteGeographique(
                existant.id(), cmd.code(), cmd.libelle(), cmd.description(), cmd.statut()
        );
        typeUniteGeographiqueOutputPort.save(modifie);
        saveTypeUniteGeographiqueVersion(modifie, cmd.actorId(), cmd.reason(), cmd.operation());
    }

    @Override
    public Id creerStatutJuridique(CreerStatutJuridiqueCmd cmd) {
        StatutJuridique sj = new StatutJuridique(
                new Id(UUID.randomUUID()), cmd.code(), cmd.libelle(), cmd.description(), cmd.statut()
        );
        statutJuridiqueOutputPort.save(sj);
        saveStatutJuridiqueVersion(sj, cmd.actorId(), cmd.reason(), cmd.operation());
        return sj.id();
    }

    @Override
    public void modifierStatutJuridique(ModifierStatutJuridiqueCmd cmd) {
        StatutJuridique existant = statutJuridiqueOutputPort.findById(cmd.id())
                .orElseThrow(() -> new IllegalArgumentException("Statut juridique introuvable : " + cmd.id()));
        StatutJuridique modifie = new StatutJuridique(
                existant.id(), cmd.code(), cmd.libelle(), cmd.description(), cmd.statut()
        );
        statutJuridiqueOutputPort.save(modifie);
        saveStatutJuridiqueVersion(modifie, cmd.actorId(), cmd.reason(), cmd.operation());
    }

    @Override
    public void activerDesactiverReferentiel(ActiverDesactiverReferentielCmd cmd) {
        StatutReference cible = cmd.actif() ? StatutReference.ACTIVE : StatutReference.INACTIVE;
        if (activerDesactiver(typeEtablissementOutputPort, cmd.id(), cible)) return;
        if (activerDesactiver(typeStructureAdministrativeOutputPort, cmd.id(), cible)) return;
        if (activerDesactiver(typeUniteGeographiqueOutputPort, cmd.id(), cible)) return;
        if (activerDesactiver(statutJuridiqueOutputPort, cmd.id(), cible)) return;
        throw new IllegalArgumentException("Referentiel introuvable : " + cmd.id());
    }

    private boolean activerDesactiver(TypeEtablissementOutputPort port, Id id, StatutReference cible) {
        return port.findById(id)
                .map(existant -> {
                    port.save(new TypeEtablissement(existant.id(), existant.code(), existant.libelle(), existant.description(), cible));
                    return true;
                })
                .orElse(false);
    }

    private boolean activerDesactiver(TypeStructureAdministrativeOutputPort port, Id id, StatutReference cible) {
        return port.findById(id)
                .map(existant -> {
                    port.save(new TypeStructureAdministrative(existant.id(), existant.code(), existant.libelle(), existant.description(), cible));
                    return true;
                })
                .orElse(false);
    }

    private boolean activerDesactiver(TypeUniteGeographiqueOutputPort port, Id id, StatutReference cible) {
        return port.findById(id)
                .map(existant -> {
                    port.save(new TypeUniteGeographique(existant.id(), existant.code(), existant.libelle(), existant.description(), cible));
                    return true;
                })
                .orElse(false);
    }

    private boolean activerDesactiver(StatutJuridiqueOutputPort port, Id id, StatutReference cible) {
        return port.findById(id)
                .map(existant -> {
                    port.save(new StatutJuridique(existant.id(), existant.code(), existant.libelle(), existant.description(), cible));
                    return true;
                })
                .orElse(false);
    }

    @Override
    public ReferentielDto getReferentielParId(Id id) {
        return typeEtablissementOutputPort.findById(id)
                .map(this::toDto)
                .or(() -> typeStructureAdministrativeOutputPort.findById(id).map(this::toDto))
                .or(() -> typeUniteGeographiqueOutputPort.findById(id).map(this::toDto))
                .or(() -> statutJuridiqueOutputPort.findById(id).map(this::toDto))
                .orElseThrow(() -> new IllegalArgumentException("Referentiel introuvable : " + id));
    }

    @Override
    public ReferentielDto getReferentielParCode(String code, String typeReferentiel) {
        return switch (typeReferentiel) {
            case TYPE_ETABLISSEMENT -> typeEtablissementOutputPort.findByCode(code)
                    .map(this::toDto)
                    .orElseThrow(() -> new IllegalArgumentException("Type d'etablissement introuvable avec le code : " + code));
            case TYPE_STRUCTURE_ADMINISTRATIVE -> typeStructureAdministrativeOutputPort.findByCode(code)
                    .map(this::toDto)
                    .orElseThrow(() -> new IllegalArgumentException("Type de structure introuvable avec le code : " + code));
            case TYPE_UNITE_GEOGRAPHIQUE -> typeUniteGeographiqueOutputPort.findByCode(code)
                    .map(this::toDto)
                    .orElseThrow(() -> new IllegalArgumentException("Type d'unite geographique introuvable avec le code : " + code));
            case STATUT_JURIDIQUE -> statutJuridiqueOutputPort.findByCode(code)
                    .map(this::toDto)
                    .orElseThrow(() -> new IllegalArgumentException("Statut juridique introuvable avec le code : " + code));
            default -> throw new IllegalArgumentException("Type de referentiel inconnu : " + typeReferentiel);
        };
    }

    @Override
    public PageResult<ReferentielDto> listerReferentiels(String typeReferentiel, PageRequest pageRequest) {
        return switch (typeReferentiel) {
            case TYPE_ETABLISSEMENT -> toPageResult(typeEtablissementOutputPort.findAll(pageRequest));
            case TYPE_STRUCTURE_ADMINISTRATIVE -> toPageResult(typeStructureAdministrativeOutputPort.findAll(pageRequest));
            case TYPE_UNITE_GEOGRAPHIQUE -> toPageResult(typeUniteGeographiqueOutputPort.findAll(pageRequest));
            case STATUT_JURIDIQUE -> toPageResult(statutJuridiqueOutputPort.findAll(pageRequest));
            default -> throw new IllegalArgumentException("Type de referentiel inconnu : " + typeReferentiel);
        };
    }

    @Override
    public PageResult<ReferentielDto> listerReferentielsActifs(String typeReferentiel, PageRequest pageRequest) {
        return switch (typeReferentiel) {
            case TYPE_ETABLISSEMENT -> toPageResult(typeEtablissementOutputPort.findAll(pageRequest));
            case TYPE_STRUCTURE_ADMINISTRATIVE -> toPageResult(typeStructureAdministrativeOutputPort.findAll(pageRequest));
            case TYPE_UNITE_GEOGRAPHIQUE -> toPageResult(typeUniteGeographiqueOutputPort.findAll(pageRequest));
            case STATUT_JURIDIQUE -> toPageResult(statutJuridiqueOutputPort.findAll(pageRequest));
            default -> throw new IllegalArgumentException("Type de referentiel inconnu : " + typeReferentiel);
        };
    }

    private <T> PageResult<ReferentielDto> toPageResult(PageResult<T> pageResult) {
        return PageResult.of(
                pageResult.getContent().stream()
                        .map(item -> {
                            if (item instanceof TypeEtablissement te) return toDto(te);
                            if (item instanceof TypeStructureAdministrative tsa) return toDto(tsa);
                            if (item instanceof TypeUniteGeographique tug) return toDto(tug);
                            if (item instanceof StatutJuridique sj) return toDto(sj);
                            throw new IllegalArgumentException("Type de référentiel inconnu : " + item.getClass());
                        })
                        .toList(),
                pageResult.getTotal(),
                pageResult.getPage(),
                pageResult.getSize()
        );
    }

    private ReferentielDto toDto(TypeEtablissement te) {
        return new ReferentielDto(te.id(), te.code(), te.libelle(), te.description(), te.statut());
    }

    private ReferentielDto toDto(TypeStructureAdministrative tsa) {
        return new ReferentielDto(tsa.id(), tsa.code(), tsa.libelle(), tsa.description(), tsa.statut());
    }

    private ReferentielDto toDto(TypeUniteGeographique tug) {
        return new ReferentielDto(tug.id(), tug.code(), tug.libelle(), tug.description(), tug.statut());
    }

    private ReferentielDto toDto(StatutJuridique sj) {
        return new ReferentielDto(sj.id(), sj.code(), sj.libelle(), sj.description(), sj.statut());
    }
}
