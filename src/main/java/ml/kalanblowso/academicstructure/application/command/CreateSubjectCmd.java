package ml.kalanblowso.academicstructure.application.command;

import java.util.UUID;

public record CreateSubjectCmd(
        UUID etablissementId,
        String code,
        String libelle,
        boolean obligatoire,
        boolean actif
) {}
