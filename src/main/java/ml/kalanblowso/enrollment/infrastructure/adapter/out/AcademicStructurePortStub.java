package ml.kalanblowso.enrollment.infrastructure.adapter.out;

import ml.kalanblowso.academicstructure.api.AcademicStructureFacade;
import ml.kalanblowso.enrollment.application.port.output.AcademicStructurePort;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class AcademicStructurePortStub implements AcademicStructurePort {

    private final AcademicStructureFacade academicStructureFacade;

    public AcademicStructurePortStub(AcademicStructureFacade academicStructureFacade) {
        this.academicStructureFacade = academicStructureFacade;
    }

    @Override
    public boolean schoolClassExiste(UUID schoolClassId) {
        return academicStructureFacade.schoolClassExists(schoolClassId);
    }

    @Override
    public Optional<ClassCapacityInfo> findClassCapacityForUpdate(UUID schoolClassId) {
        return academicStructureFacade.findClassCapacityForUpdate(schoolClassId)
                .map(v -> new ClassCapacityInfo(v.classId(), v.capacity()));
    }
}
