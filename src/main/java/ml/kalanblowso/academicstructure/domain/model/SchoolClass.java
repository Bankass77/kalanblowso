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
        boolean actif
) {
    public SchoolClass {
        ModelValidation.requiredId(id, "L'identifiant");
        etablissementId = ModelValidation.requiredId(etablissementId, "L'etablissement");
        codeClasse = ModelValidation.requiredText(codeClasse, "Le code classe");
    }
}
