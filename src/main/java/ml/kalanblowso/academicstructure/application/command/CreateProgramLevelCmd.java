package ml.kalanblowso.academicstructure.application.command;

import java.util.UUID;

public record CreateProgramLevelCmd(UUID programId, String libelle, int ordre) {
}
