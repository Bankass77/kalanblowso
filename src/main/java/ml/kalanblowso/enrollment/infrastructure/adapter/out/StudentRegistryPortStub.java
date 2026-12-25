package ml.kalanblowso.enrollment.infrastructure.adapter.out;

import ml.kalanblowso.enrollment.application.port.output.StudentRegistryPort;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Stub temporaire du port studentregistry : todo lier a la facade externe une fois le contrat
 * methodes accorde (apprenant existe). En attendant, tout apprenant est considere existant.
 */
@Component
public class StudentRegistryPortStub implements StudentRegistryPort {
    @Override
    public boolean learnerExiste(UUID learnerId) {
        return true;
    }
}
