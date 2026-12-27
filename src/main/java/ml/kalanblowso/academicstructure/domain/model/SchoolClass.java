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
        UUID schoolYearId,
        Integer capacite,
        UUID programLevelId
) {
    public SchoolClass {
        ModelValidation.requiredId(id, "L'identifiant");
        etablissementId = ModelValidation.requiredId(etablissementId, "L'etablissement");
        codeClasse = ModelValidation.requiredText(codeClasse, "Le code classe");
        schoolYearId = ModelValidation.requiredId(schoolYearId, "L'année scolaire");
        capacite = ModelValidation.requiredId(capacite, "La capacité");
        if (capacite < 1) {
            throw new IllegalArgumentException("La capacité doit être supérieure ou égale à 1");
        }
        // programLevelId nullable: choisi par l'admin; absence refusée au calcul de moyenne.
    }

    public boolean aDeLaPlace(long effectifActuel) {
        return effectifActuel < capacite;
    }
}
