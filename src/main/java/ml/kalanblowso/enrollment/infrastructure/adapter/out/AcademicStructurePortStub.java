package ml.kalanblowso.enrollment.infrastructure.adapter.out;

import ml.kalanblowso.enrollment.application.port.output.AcademicStructurePort;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Stub temporaire du port academicstructure : todo lier a la facade externe. En attendant,
 * toute classe existe.
 */
@Component
public class AcademicStructurePortStub implements AcademicStructurePort {
    @Override
    public boolean schoolClassExiste(UUID schoolClassId) {
        return true;
    }
}
