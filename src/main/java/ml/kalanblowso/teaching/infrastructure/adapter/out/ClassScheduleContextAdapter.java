package ml.kalanblowso.teaching.infrastructure.adapter.out;

import ml.kalanblowso.academicstructure.api.AcademicStructureFacade;
import ml.kalanblowso.academicstructure.domain.vo.SchoolClassId;
import ml.kalanblowso.teaching.application.port.output.ClassScheduleContext;
import ml.kalanblowso.teaching.application.port.output.ClassScheduleContextPort;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class ClassScheduleContextAdapter implements ClassScheduleContextPort {

    private final AcademicStructureFacade academicStructureFacade;

    public ClassScheduleContextAdapter(AcademicStructureFacade academicStructureFacade) {
        this.academicStructureFacade = academicStructureFacade;
    }

    @Override
    public Optional<ClassScheduleContext> findByClassId(UUID classId) {
        return academicStructureFacade.findSchoolClass(new SchoolClassId(classId))
                .map(v -> new ClassScheduleContext(classId, v.etablissementId(), v.schoolYearId()));
    }
}
