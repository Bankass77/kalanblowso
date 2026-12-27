package ml.kalanblowso.studentregistry.domain.model;

import ml.kalanblowso.studentregistry.domain.vo.LearnerId;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Agrégat Learner (dossier apprenant stable).
 */
public record Learner(
        LearnerId id,
        Person personne,
        String matricule,
        boolean statutActif,
        Set<UUID> responsableIds,
        Sexe sexe
) {
    public Learner {
        ModelValidation.requiredId(id, "L'identifiant");
        ModelValidation.requiredPerson(personne, "La personne");
        matricule = ModelValidation.requiredText(matricule, "Le matricule");
        responsableIds = responsableIds == null ? Set.of() : Set.copyOf(responsableIds);
        sexe = sexe == null ? Sexe.NON_RENSEIGNE : sexe;
    }

    public Learner(LearnerId id, Person personne, String matricule, boolean statutActif) {
        this(id, personne, matricule, statutActif, Set.of(), Sexe.NON_RENSEIGNE);
    }

    public Learner(LearnerId id, Person personne, String matricule, boolean statutActif, Set<UUID> responsableIds) {
        this(id, personne, matricule, statutActif, responsableIds, Sexe.NON_RENSEIGNE);
    }

    /**
     * Lie un responsable a cet apprenant et retourne une copie mise a jour.
     */
    public Learner ajouterResponsable(UUID guardianId) {
        ModelValidation.requiredId(new LearnerId(guardianId), "L'identifiant du responsable");
        Set<UUID> misesAJour = new HashSet<>(responsableIds);
        misesAJour.add(guardianId);
        return new Learner(id, personne, matricule, statutActif, misesAJour, sexe);
    }
}
