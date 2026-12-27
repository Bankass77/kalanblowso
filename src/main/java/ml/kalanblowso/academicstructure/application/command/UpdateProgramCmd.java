package ml.kalanblowso.academicstructure.application.command;

import java.util.UUID;

public record UpdateProgramCmd(UUID id, String code, String nom, String etablissementId, boolean actif) {
}
