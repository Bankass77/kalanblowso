package ml.kalanblowso.teaching.application.port.output;

import java.util.Optional;
import java.util.UUID;

public interface ClassScheduleContextPort {
    Optional<ClassScheduleContext> findByClassId(UUID classId);
}
