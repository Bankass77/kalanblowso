package ml.kalanblowso.organization.application.port.input;

import ml.kalanblowso.organization.application.usecases.UniteGeographiqueUseCase;
import ml.kalanblowso.organization.application.command.CreerUniteGeographiqueCmd;
import ml.kalanblowso.organization.application.command.ModifierUniteGeographiqueCmd;
import ml.kalanblowso.organization.application.command.ChangerStatutUniteGeographiqueCmd;
import ml.kalanblowso.organization.domain.dto.UniteGeographiqueDto;
import ml.kalanblowso.organization.domain.model.ModelValidation;
import ml.kalanblowso.organization.domain.model.StatutUniteGeographique;
import ml.kalanblowso.organization.domain.model.UniteGeographique;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.application.port.output.UniteGeographiqueOutputPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Transactional
@Service
public class UniteGeographiqueInputPort implements UniteGeographiqueUseCase {

    private final UniteGeographiqueOutputPort uniteGeographiqueOutputPort;

    public UniteGeographiqueInputPort(UniteGeographiqueOutputPort uniteGeographiqueOutputPort) {
        this.uniteGeographiqueOutputPort = uniteGeographiqueOutputPort;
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
        return unite.id();
    }

    @Override
    public void modifierUniteGeographique(ModifierUniteGeographiqueCmd cmd) {
        UniteGeographique existant = uniteGeographiqueOutputPort.findById(cmd.id())
                .orElseThrow(() -> new IllegalArgumentException("Unite geographique introuvable : " + cmd.id()));

        UniteGeographique modifie = new UniteGeographique(
                existant.id(),
                cmd.code(),
                cmd.nom(),
                cmd.typeUniteGeographiqueId(),
                cmd.statut()
        );
        uniteGeographiqueOutputPort.save(modifie);
    }

    @Override
    public void supprimerUniteGeographique(Id id) {
        if (!uniteGeographiqueOutputPort.existsById(id)) {
            throw new IllegalArgumentException("Unite geographique introuvable : " + id);
        }
        uniteGeographiqueOutputPort.deleteById(id);
    }

    @Override
    public void changerStatutUniteGeographique(ChangerStatutUniteGeographiqueCmd cmd) {
        UniteGeographique existant = uniteGeographiqueOutputPort.findById(cmd.id())
                .orElseThrow(() -> new IllegalArgumentException("Unite geographique introuvable : " + cmd.id()));

        UniteGeographique modifie = new UniteGeographique(
                existant.id(),
                existant.code(),
                existant.nom(),
                existant.typeUniteGeographiqueId(),
                cmd.statut()
        );
        uniteGeographiqueOutputPort.save(modifie);
    }

    @Override
    public UniteGeographiqueDto getUniteGeographiqueParId(Id id) {
        return uniteGeographiqueOutputPort.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new IllegalArgumentException("Unite geographique introuvable : " + id));
    }

    @Override
    public UniteGeographiqueDto getUniteGeographiqueParCode(String code) {
        return uniteGeographiqueOutputPort.findByCode(code)
                .map(this::toDto)
                .orElseThrow(() -> new IllegalArgumentException("Unite geographique introuvable avec le code : " + code));
    }

    @Override
    public List<UniteGeographiqueDto> listerUnitesGeographiques() {
        return uniteGeographiqueOutputPort.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<UniteGeographiqueDto> listerUnitesGeographiquesParType(Id typeUniteGeographiqueId) {
        return uniteGeographiqueOutputPort.findByTypeUniteGeographiqueId(typeUniteGeographiqueId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<UniteGeographiqueDto> listerUnitesGeographiquesParStatut(String statut) {
        StatutUniteGeographique s = StatutUniteGeographique.valueOf(statut);
        return uniteGeographiqueOutputPort.findByStatut(s).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    private UniteGeographiqueDto toDto(UniteGeographique u) {
        return new UniteGeographiqueDto(
                u.id(), u.code(), u.nom(), u.typeUniteGeographiqueId(), u.statut()
        );
    }
}
