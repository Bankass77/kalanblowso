package ml.kalanblowso.academicstructure.application.command;

import java.util.UUID;

public record CreateSchoolClassCmd(
        UUID etablissementId,
        String codeClasse,
        int niveauOrdre,
        UUID schoolYearId,
        Integer capacite,
        UUID programLevelId
) {}
