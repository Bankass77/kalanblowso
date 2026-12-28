package ml.kalanblowso.teaching.application.port.output;

import java.util.UUID;

public record SubjectScheduleInfo(UUID subjectId, UUID establishmentId, boolean active) {}
