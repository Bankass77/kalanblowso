package ml.kalanblowso.academicstructure.application.command;

import java.util.UUID;

public record UpdateSubjectCmd(
        UUID id,
        String code,
        String libelle,
        boolean obligatoire,
        boolean actif
) {}
