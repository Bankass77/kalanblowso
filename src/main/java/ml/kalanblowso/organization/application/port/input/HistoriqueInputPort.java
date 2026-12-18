package ml.kalanblowso.organization.application.port.input;

import ml.kalanblowso.organization.application.usecases.HistoriqueUseCase;
import ml.kalanblowso.organization.domain.model.EtablissementVersion;
import ml.kalanblowso.organization.domain.model.GroupeScolaireVersion;
import ml.kalanblowso.organization.domain.model.StatutJuridiqueVersion;
import ml.kalanblowso.organization.domain.model.StructureAdministrativeVersion;
import ml.kalanblowso.organization.domain.model.TypeEtablissementVersion;
import ml.kalanblowso.organization.domain.model.TypeStructureAdministrativeVersion;
import ml.kalanblowso.organization.domain.model.TypeUniteGeographiqueVersion;
import ml.kalanblowso.organization.domain.model.UniteGeographiqueVersion;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.application.port.output.EtablissementVersionOutputPort;
import ml.kalanblowso.organization.application.port.output.GroupeScolaireVersionOutputPort;
import ml.kalanblowso.organization.application.port.output.StatutJuridiqueVersionOutputPort;
import ml.kalanblowso.organization.application.port.output.StructureAdministrativeVersionOutputPort;
import ml.kalanblowso.organization.application.port.output.TypeEtablissementVersionOutputPort;
import ml.kalanblowso.organization.application.port.output.TypeStructureAdministrativeVersionOutputPort;
import ml.kalanblowso.organization.application.port.output.TypeUniteGeographiqueVersionOutputPort;
import ml.kalanblowso.organization.application.port.output.UniteGeographiqueVersionOutputPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Predicate;

/**
 * Consultation de l'historique bitemporel d'un agrégat.
 * Le type d'agrégat est attendu parmi :
 * ETABLISSEMENT, GROUPE_SCOLAIRE, STRUCTURE_ADMINISTRATIVE, UNITE_GEOGRAPHIQUE,
 * TYPE_ETABLISSEMENT, TYPE_STRUCTURE_ADMINISTRATIVE, TYPE_UNITE_GEOGRAPHIQUE, STATUT_JURIDIQUE.
 */
@Transactional(readOnly = true)
@Service
public class HistoriqueInputPort implements HistoriqueUseCase {

    private final EtablissementVersionOutputPort etablissementVersionOutputPort;
    private final GroupeScolaireVersionOutputPort groupeScolaireVersionOutputPort;
    private final StructureAdministrativeVersionOutputPort structureAdministrativeVersionOutputPort;
    private final UniteGeographiqueVersionOutputPort uniteGeographiqueVersionOutputPort;
    private final TypeEtablissementVersionOutputPort typeEtablissementVersionOutputPort;
    private final TypeStructureAdministrativeVersionOutputPort typeStructureAdministrativeVersionOutputPort;
    private final TypeUniteGeographiqueVersionOutputPort typeUniteGeographiqueVersionOutputPort;
    private final StatutJuridiqueVersionOutputPort statutJuridiqueVersionOutputPort;

    public HistoriqueInputPort(
            EtablissementVersionOutputPort etablissementVersionOutputPort,
            GroupeScolaireVersionOutputPort groupeScolaireVersionOutputPort,
            StructureAdministrativeVersionOutputPort structureAdministrativeVersionOutputPort,
            UniteGeographiqueVersionOutputPort uniteGeographiqueVersionOutputPort,
            TypeEtablissementVersionOutputPort typeEtablissementVersionOutputPort,
            TypeStructureAdministrativeVersionOutputPort typeStructureAdministrativeVersionOutputPort,
            TypeUniteGeographiqueVersionOutputPort typeUniteGeographiqueVersionOutputPort,
            StatutJuridiqueVersionOutputPort statutJuridiqueVersionOutputPort) {
        this.etablissementVersionOutputPort = etablissementVersionOutputPort;
        this.groupeScolaireVersionOutputPort = groupeScolaireVersionOutputPort;
        this.structureAdministrativeVersionOutputPort = structureAdministrativeVersionOutputPort;
        this.uniteGeographiqueVersionOutputPort = uniteGeographiqueVersionOutputPort;
        this.typeEtablissementVersionOutputPort = typeEtablissementVersionOutputPort;
        this.typeStructureAdministrativeVersionOutputPort = typeStructureAdministrativeVersionOutputPort;
        this.typeUniteGeographiqueVersionOutputPort = typeUniteGeographiqueVersionOutputPort;
        this.statutJuridiqueVersionOutputPort = statutJuridiqueVersionOutputPort;
    }

    @Override
    public Object getHistorique(Id aggregateId, String typeAggregate) {
        return switch (typeAggregate.toUpperCase()) {
            case "ETABLISSEMENT" -> etablissementVersionOutputPort.findByAggregateId(aggregateId);
            case "GROUPE_SCOLAIRE" -> groupeScolaireVersionOutputPort.findByAggregateId(aggregateId);
            case "STRUCTURE_ADMINISTRATIVE" -> structureAdministrativeVersionOutputPort.findByAggregateId(aggregateId);
            case "UNITE_GEOGRAPHIQUE" -> uniteGeographiqueVersionOutputPort.findByAggregateId(aggregateId);
            case "TYPE_ETABLISSEMENT" -> typeEtablissementVersionOutputPort.findByAggregateId(aggregateId);
            case "TYPE_STRUCTURE_ADMINISTRATIVE" -> typeStructureAdministrativeVersionOutputPort.findByAggregateId(aggregateId);
            case "TYPE_UNITE_GEOGRAPHIQUE" -> typeUniteGeographiqueVersionOutputPort.findByAggregateId(aggregateId);
            case "STATUT_JURIDIQUE" -> statutJuridiqueVersionOutputPort.findByAggregateId(aggregateId);
            default -> throw new IllegalArgumentException("Type d'agrégat inconnu pour l'historique : " + typeAggregate);
        };
    }

    @Override
    public Object getVersionALaDate(Id aggregateId, String typeAggregate, LocalDate date) {
        return switch (typeAggregate.toUpperCase()) {
            case "ETABLISSEMENT" -> premierValide(etablissementVersionOutputPort.findByAggregateId(aggregateId), v -> v.metadonnees().validite().contient(date));
            case "GROUPE_SCOLAIRE" -> premierValide(groupeScolaireVersionOutputPort.findByAggregateId(aggregateId), v -> v.metadonnees().validite().contient(date));
            case "STRUCTURE_ADMINISTRATIVE" -> premierValide(structureAdministrativeVersionOutputPort.findByAggregateId(aggregateId), v -> v.metadonnees().validite().contient(date));
            case "UNITE_GEOGRAPHIQUE" -> premierValide(uniteGeographiqueVersionOutputPort.findByAggregateId(aggregateId), v -> v.metadonnees().validite().contient(date));
            case "TYPE_ETABLISSEMENT" -> premierValide(typeEtablissementVersionOutputPort.findByAggregateId(aggregateId), v -> v.metadonnees().validite().contient(date));
            case "TYPE_STRUCTURE_ADMINISTRATIVE" -> premierValide(typeStructureAdministrativeVersionOutputPort.findByAggregateId(aggregateId), v -> v.metadonnees().validite().contient(date));
            case "TYPE_UNITE_GEOGRAPHIQUE" -> premierValide(typeUniteGeographiqueVersionOutputPort.findByAggregateId(aggregateId), v -> v.metadonnees().validite().contient(date));
            case "STATUT_JURIDIQUE" -> premierValide(statutJuridiqueVersionOutputPort.findByAggregateId(aggregateId), v -> v.metadonnees().validite().contient(date));
            default -> throw new IllegalArgumentException("Type d'agrégat inconnu pour l'historique : " + typeAggregate);
        };
    }

    private <T> T premierValide(List<T> versions, Predicate<T> valide) {
        return versions.stream()
                .filter(valide)
                .findFirst()
                .orElse(null);
    }
}
