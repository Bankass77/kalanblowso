package ml.kalanblowso.teaching.application.port.output;

import java.util.UUID;

public interface TeacherEligibilityPort {
    boolean isActiveTeacherInEstablishment(UUID teacherId, UUID establishmentId);
}
