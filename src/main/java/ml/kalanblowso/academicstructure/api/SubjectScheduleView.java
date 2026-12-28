package ml.kalanblowso.academicstructure.api;

import java.util.UUID;

public record SubjectScheduleView(UUID subjectId, UUID etablissementId, boolean active) {
}
