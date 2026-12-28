package ml.kalanblowso.teaching.infrastructure.adapter.out;

import ml.kalanblowso.schoolyear.api.SchoolYearFacade;
import ml.kalanblowso.teaching.application.port.output.SchoolYearPeriod;
import ml.kalanblowso.teaching.application.port.output.SchoolYearPeriodPort;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class SchoolYearPeriodAdapter implements SchoolYearPeriodPort {

    private final SchoolYearFacade schoolYearFacade;

    public SchoolYearPeriodAdapter(SchoolYearFacade schoolYearFacade) {
        this.schoolYearFacade = schoolYearFacade;
    }

    @Override
    public Optional<SchoolYearPeriod> findById(UUID schoolYearId) {
        return schoolYearFacade.findSchoolYearById(schoolYearId)
                .map(v -> new SchoolYearPeriod(schoolYearId, v.dateDebut(), v.dateFin()));
    }
}
