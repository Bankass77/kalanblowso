package ml.kalanblowso.organization.application.port.input;

import ml.kalanblowso.organization.application.usecases.GroupeScolaireUseCase;
import ml.kalanblowso.organization.application.command.CreerGroupeScolaireCmd;
import ml.kalanblowso.organization.application.command.ModifierGroupeScolaireCmd;
import ml.kalanblowso.organization.application.command.ChangerStatutGroupeScolaireCmd;
import ml.kalanblowso.organization.domain.dto.GroupeScolaireDto;
import ml.kalanblowso.organization.domain.model.GroupeScolaire;
import ml.kalanblowso.organization.domain.model.ModelValidation;
import ml.kalanblowso.organization.domain.model.StatutGroupeScolaire;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.application.port.output.GroupeScolaireOutputPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Transactional
@Service
public class GroupeScolaireInputPort implements GroupeScolaireUseCase {

    private final GroupeScolaireOutputPort groupeScolaireOutputPort;

    public GroupeScolaireInputPort(GroupeScolaireOutputPort groupeScolaireOutputPort) {
        this.groupeScolaireOutputPort = groupeScolaireOutputPort;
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
        return groupeScolaire.id();
    }

    @Override
    public void modifierGroupeScolaire(ModifierGroupeScolaireCmd cmd) {
        GroupeScolaire existant = groupeScolaireOutputPort.findById(cmd.id())
                .orElseThrow(() -> new IllegalArgumentException("Groupe scolaire introuvable : " + cmd.id()));

        GroupeScolaire modifie = new GroupeScolaire(
                existant.id(),
                cmd.code(),
                cmd.nomOfficiel(),
                cmd.nomUsuel(),
                cmd.statut()
        );
        groupeScolaireOutputPort.save(modifie);
    }

    @Override
    public void supprimerGroupeScolaire(Id id) {
        if (!groupeScolaireOutputPort.existsById(id)) {
            throw new IllegalArgumentException("Groupe scolaire introuvable : " + id);
        }
        groupeScolaireOutputPort.deleteById(id);
    }

    @Override
    public void changerStatutGroupeScolaire(ChangerStatutGroupeScolaireCmd cmd) {
        GroupeScolaire existant = groupeScolaireOutputPort.findById(cmd.id())
                .orElseThrow(() -> new IllegalArgumentException("Groupe scolaire introuvable : " + cmd.id()));

        GroupeScolaire modifie = new GroupeScolaire(
                existant.id(),
                existant.code(),
                existant.nomOfficiel(),
                existant.nomUsuel(),
                cmd.statut()
        );
        groupeScolaireOutputPort.save(modifie);
    }

    @Override
    public GroupeScolaireDto getGroupeScolaireParId(Id id) {
        return groupeScolaireOutputPort.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new IllegalArgumentException("Groupe scolaire introuvable : " + id));
    }

    @Override
    public GroupeScolaireDto getGroupeScolaireParCode(String code) {
        return groupeScolaireOutputPort.findByCode(code)
                .map(this::toDto)
                .orElseThrow(() -> new IllegalArgumentException("Groupe scolaire introuvable avec le code : " + code));
    }

    @Override
    public List<GroupeScolaireDto> listerGroupesScolaires() {
        return groupeScolaireOutputPort.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<GroupeScolaireDto> listerGroupesScolairesParStatut(String statut) {
        StatutGroupeScolaire s = StatutGroupeScolaire.valueOf(statut);
        return groupeScolaireOutputPort.findByStatut(s).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    private GroupeScolaireDto toDto(GroupeScolaire g) {
        return new GroupeScolaireDto(
                g.id(), g.code(), g.nomOfficiel(), g.nomUsuel(), g.statut()
        );
    }
}
