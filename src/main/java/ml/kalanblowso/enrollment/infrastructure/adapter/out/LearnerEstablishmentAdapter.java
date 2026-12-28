package ml.kalanblowso.enrollment.infrastructure.adapter.out;

import ml.kalanblowso.academicstructure.api.AcademicStructureFacade;
import ml.kalanblowso.academicstructure.domain.vo.SchoolClassId;
import ml.kalanblowso.enrollment.api.EnrollmentFacade;
import ml.kalanblowso.identityaccess.api.LearnerEstablishmentPort;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class LearnerEstablishmentAdapter implements LearnerEstablishmentPort {

    private final EnrollmentFacade enrollmentFacade;
    private final AcademicStructureFacade academicStructureFacade;

    public LearnerEstablishmentAdapter(EnrollmentFacade enrollmentFacade,
                                       AcademicStructureFacade academicStructureFacade) {
        this.enrollmentFacade = enrollmentFacade;
        this.academicStructureFacade = academicStructureFacade;
    }

    @Override
    public Optional<UUID> findEstablishmentIdForLearner(UUID learnerId) {
        return enrollmentFacade.findCurrentClassIdForLearner(learnerId)
                .flatMap(classId -> academicStructureFacade.findSchoolClassById(classId)
                        .map(sc -> sc.etablissementId()));
    }
}
