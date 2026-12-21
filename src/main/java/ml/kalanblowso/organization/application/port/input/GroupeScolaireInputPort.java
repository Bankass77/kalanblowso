package ml.kalanblowso.organization.application.port.input;

import ml.kalanblowso.organization.application.usecases.GroupeScolaireUseCase;
import ml.kalanblowso.organization.application.command.CreerGroupeScolaireCmd;
import ml.kalanblowso.organization.application.command.ModifierGroupeScolaireCmd;
import ml.kalanblowso.organization.application.command.ChangerStatutGroupeScolaireCmd;
import ml.kalanblowso.organization.domain.dto.GroupeScolaireDto;
import ml.kalanblowso.organization.domain.model.GroupeScolaire;
import ml.kalanblowso.organization.domain.model.GroupeScolaireVersion;
import ml.kalanblowso.organization.domain.model.MetadonneesVersion;
import ml.kalanblowso.organization.domain.model.PeriodeConnaissance;
import ml.kalanblowso.organization.domain.model.PeriodeValidite;
import ml.kalanblowso.organization.domain.model.StatutGroupeScolaire;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.domain.vo.PageRequest;
import ml.kalanblowso.organization.domain.vo.PageResult;
import ml.kalanblowso.organization.application.port.output.GroupeScolaireOutputPort;
import ml.kalanblowso.organization.application.port.output.GroupeScolaireVersionOutputPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Transactional
@Service
public class GroupeScolaireInputPort implements GroupeScolaireUseCase {

    public static final String GROUPE_SCOLAIRE_INTROUVABLE = "Groupe scolaire introuvable : ";
    private final GroupeScolaireOutputPort groupeScolaireOutputPort;
    private final GroupeScolaireVersionOutputPort groupeScolaireVersionOutputPort;

    public GroupeScolaireInputPort(GroupeScolaireOutputPort groupeScolaireOutputPort,
                                   GroupeScolaireVersionOutputPort groupeScolaireVersionOutputPort) {
        this.groupeScolaireOutputPort = groupeScolaireOutputPort;
        this.groupeScolaireVersionOutputPort = groupeScolaireVersionOutputPort;
    }

    private void saveVersion(GroupeScolaire groupeScolaire, UUID actorId, String reason, String operation) {
        Instant now = Instant.now();
        GroupeScolaireVersion version = new GroupeScolaireVersion(
                new Id(UUID.randomUUID()),
                groupeScolaire.id(),
                groupeScolaire,
                new MetadonneesVersion(
                        new PeriodeValidite(java.time.LocalDate.now(ZoneId.systemDefault()), null),
                        new PeriodeConnaissance(now, null),
                        new Id(actorId),
                        reason,
                        operation
                )
        );
        groupeScolaireVersionOutputPort.save(version);
    }

    @Override
    public Id creerGroupeScolaire(CreerGroupeScolaireCmd cmd) {
        GroupeScolaire groupeScolaire = new GroupeScolaire(
                new Id(UUID.randomUUID()),
                cmd.code(),
                cmd.nomOfficiel(),
                cmd.nomUsuel(),
                cmd.statut()
        );
        groupeScolaireOutputPort.save(groupeScolaire);
        saveVersion(groupeScolaire, cmd.actorId(), cmd.reason(), cmd.operation());
        return groupeScolaire.id();
    }

    @Override
    public void modifierGroupeScolaire(ModifierGroupeScolaireCmd cmd) {
        GroupeScolaire existant = groupeScolaireOutputPort.findById(cmd.id())
                .orElseThrow(() -> new IllegalArgumentException(GROUPE_SCOLAIRE_INTROUVABLE + cmd.id()));

        GroupeScolaire modifie = new GroupeScolaire(
                existant.id(),
                cmd.code(),
                cmd.nomOfficiel(),
                cmd.nomUsuel(),
                cmd.statut()
        );
        groupeScolaireOutputPort.save(modifie);
        saveVersion(modifie, cmd.actorId(), cmd.reason(), cmd.operation());
    }

    @Override
    public void supprimerGroupeScolaire(Id id) {
        if (!groupeScolaireOutputPort.existsById(id)) {
            throw new IllegalArgumentException(GROUPE_SCOLAIRE_INTROUVABLE + id);
        }
        groupeScolaireOutputPort.deleteById(id);
    }

    @Override
    public void changerStatutGroupeScolaire(ChangerStatutGroupeScolaireCmd cmd) {
        GroupeScolaire existant = groupeScolaireOutputPort.findById(cmd.id())
                .orElseThrow(() -> new IllegalArgumentException(GROUPE_SCOLAIRE_INTROUVABLE + cmd.id()));

        GroupeScolaire modifie = new GroupeScolaire(
                existant.id(),
                existant.code(),
                existant.nomOfficiel(),
                existant.nomUsuel(),
                cmd.statut()
        );
        groupeScolaireOutputPort.save(modifie);
        saveVersion(modifie, cmd.actorId(), cmd.reason(), cmd.operation());
    }

    @Override
    public GroupeScolaireDto getGroupeScolaireParId(Id id) {
        return groupeScolaireOutputPort.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new IllegalArgumentException(GROUPE_SCOLAIRE_INTROUVABLE + id));
    }

    @Override
    public GroupeScolaireDto getGroupeScolaireParCode(String code) {
        return groupeScolaireOutputPort.findByCode(code)
                .map(this::toDto)
                .orElseThrow(() -> new IllegalArgumentException(GROUPE_SCOLAIRE_INTROUVABLE+" avec le code : " + code));
    }

    @Override
    public PageResult<GroupeScolaireDto> listerGroupesScolaires(PageRequest pageRequest) {
        var page = groupeScolaireOutputPort.findAll(pageRequest);
        return PageResult.of(
                page.getContent().stream().map(this::toDto).toList(),
                page.getTotal(),
                page.getPage(),
                page.getSize()
        );
    }

    @Override
    public List<GroupeScolaireDto> listerGroupesScolairesParStatut(String statut) {
        StatutGroupeScolaire s = StatutGroupeScolaire.valueOf(statut);
        return groupeScolaireOutputPort.findByStatut(s).stream()
                .map(this::toDto)
                .toList();
    }

    private GroupeScolaireDto toDto(GroupeScolaire g) {
        return new GroupeScolaireDto(
                g.id(), g.code(), g.nomOfficiel(), g.nomUsuel(), g.statut()
        );
    }
}
