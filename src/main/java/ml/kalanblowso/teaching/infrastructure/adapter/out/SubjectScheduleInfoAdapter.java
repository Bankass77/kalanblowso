package ml.kalanblowso.teaching.infrastructure.adapter.out;

import ml.kalanblowso.academicstructure.api.AcademicStructureFacade;
import ml.kalanblowso.teaching.application.port.output.SubjectScheduleInfo;
import ml.kalanblowso.teaching.application.port.output.SubjectScheduleInfoPort;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class SubjectScheduleInfoAdapter implements SubjectScheduleInfoPort {

    private final AcademicStructureFacade academicStructureFacade;

    public SubjectScheduleInfoAdapter(AcademicStructureFacade academicStructureFacade) {
        this.academicStructureFacade = academicStructureFacade;
    }

    @Override
    public Optional<SubjectScheduleInfo> findById(UUID subjectId) {
        return academicStructureFacade.findSubjectScheduleInfo(subjectId)
                .map(s -> new SubjectScheduleInfo(s.subjectId(), s.etablissementId(), s.active()));
    }
}
