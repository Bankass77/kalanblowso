package ml.kalanblowso.academicstructure.application.command;

import java.util.UUID;

public record UpdateProgramLevelCmd(UUID id, UUID programId, String libelle, int ordre, boolean actif) {
}
