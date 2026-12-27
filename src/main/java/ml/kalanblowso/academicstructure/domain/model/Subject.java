package ml.kalanblowso.academicstructure.domain.model;

import java.util.UUID;

/**
 * Matiere configuree dans un programme.
 */
public record Subject(
        UUID id,
        String code,
        String libelle,
        boolean obligatoire,
        boolean actif,
        UUID etablissementId,
        /**
         * Obsolète : le coefficient sera porté par la liaison
         * programme-niveau-matière (program_level_subject). Ne pas utiliser
         * pour le calcul de moyenne (pas de défaut).
         */
        @Deprecated(forRemoval = false)
        Double coefficient
) {
    public Subject {
        code = ModelValidation.requiredText(code, "Le code");
        libelle = ModelValidation.requiredText(libelle, "Le libelle");
        etablissementId = ModelValidation.requiredId(etablissementId, "L'etablissement");
    }
}
