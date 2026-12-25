package ml.kalanblowso.academicstructure.domain.model;

import ml.kalanblowso.academicstructure.domain.vo.ProgramId;

/**
 * Agrégat Program (offre pedagogique locale d'un etablissement).
 */
public record Program(
        ProgramId id,
        String code,
        String nom,
        String etablissementId,
        boolean actif
) {
    public Program {
        ModelValidation.requiredId(id, "L'identifiant");
        code = ModelValidation.requiredText(code, "Le code");
        nom = ModelValidation.requiredText(nom, "Le nom");
    }
}
