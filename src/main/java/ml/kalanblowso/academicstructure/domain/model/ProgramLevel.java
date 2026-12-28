package ml.kalanblowso.academicstructure.domain.model;

import ml.kalanblowso.academicstructure.domain.vo.ProgramId;

import java.util.UUID;

/**
 * Niveau couvert par un programme.
 */
public record ProgramLevel(
        UUID id,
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
