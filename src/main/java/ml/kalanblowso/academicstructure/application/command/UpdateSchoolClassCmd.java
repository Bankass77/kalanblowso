package ml.kalanblowso.academicstructure.application.command;

import java.util.UUID;

public record UpdateSchoolClassCmd(
        UUID id,
        UUID etablissementId,
        String codeClasse,
        int niveauOrdre,
        boolean actif,
        UUID schoolYearId,
        Integer capacite,
        UUID programLevelId
) {}
