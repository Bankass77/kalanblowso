package ml.kalanblowso.academicstructure.domain.model;

import ml.kalanblowso.academicstructure.domain.vo.PedagogicalGroupId;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Affectation d'un élève à un groupe pédagogique.
 * Règle A5 : un élève n'appartient qu'à un seul groupe (actif) par classe.
 */
public record PedagogicalGroupMembership(
        UUID id,
        PedagogicalGroupId groupId,
        UUID learnerId,
        LocalDate dateDebut,
        LocalDate dateFin,
        boolean actif
) {
    public PedagogicalGroupMembership {
        if (id == null) throw new IllegalArgumentException("L'identifiant de l'affectation groupe est obligatoire");
        if (groupId == null) throw new IllegalArgumentException("Le groupe est obligatoire");
        if (learnerId == null) throw new IllegalArgumentException("L'apprenant est obligatoire");
        if (dateDebut == null) throw new IllegalArgumentException("La date de début est obligatoire");
        if (dateFin != null && dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException("La date de fin ne peut pas précéder la date de début");
        }
    }
}
