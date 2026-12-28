package ml.kalanblowso.teaching.application.port.output;

import java.util.UUID;

public record ClassScheduleContext(UUID classId, UUID establishmentId, UUID schoolYearId) {}
