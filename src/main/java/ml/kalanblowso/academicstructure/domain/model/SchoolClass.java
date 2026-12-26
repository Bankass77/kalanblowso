package ml.kalanblowso.academicstructure.domain.model;

import ml.kalanblowso.academicstructure.domain.vo.SchoolClassId;

import java.util.UUID;

/**
 * Agrégat SchoolClass (classe pour une annee donnee).
 */
public record SchoolClass(
        SchoolClassId id,
        UUID etablissementId,
        String codeClasse,
        int niveauOrdre,
        boolean actif,
        String anneeScolaire,
        Integer capacite
) {
    public SchoolClass {
        ModelValidation.requiredId(id, "L'identifiant");
        etablissementId = ModelValidation.requiredId(etablissementId, "L'etablissement");
        codeClasse = ModelValidation.requiredText(codeClasse, "Le code classe");
        anneeScolaire = ModelValidation.requiredText(anneeScolaire, "L'annee scolaire");
        capacite = ModelValidation.requiredId(capacite, "La capacité");
        if (capacite < 1) {
            throw new IllegalArgumentException("La capacité doit être supérieure ou égale à 1");
        }
    }

    public boolean aDeLaPlace(long effectifActuel) {
        return effectifActuel < capacite;
    }
}
