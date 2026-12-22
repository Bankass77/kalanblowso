package ml.kalanblowso.enrollment.infrastructure.adapter.out;

import ml.kalanblowso.enrollment.application.port.output.SchoolYearPort;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Stub temporaire du port schoolyear : todo lier a la facade externe. En attendant,
 * toute annee scolaire existe et est ouverte.
 */
@Component
public class SchoolYearPortStub implements SchoolYearPort {
    @Override
    public boolean schoolYearExiste(UUID schoolYearId) {
        return true;
    }

    @Override
    public boolean estCloturee(UUID schoolYearId) {
        return false;
    }
}
