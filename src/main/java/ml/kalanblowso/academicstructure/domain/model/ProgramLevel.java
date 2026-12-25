package ml.kalanblowso.academicstructure.domain.model;

import ml.kalanblowso.academicstructure.domain.vo.ProgramId;

/**
 * Niveau couvert par un programme.
 */
public record ProgramLevel(
        java.util.UUID id,
        ProgramId programId,
        String libelle,
        int ordre,
        boolean actif
) {
    public ProgramLevel {
        ModelValidation.requiredId(programId, "Le programme");
        libelle = ModelValidation.requiredText(libelle, "Le libelle");
    }
}
