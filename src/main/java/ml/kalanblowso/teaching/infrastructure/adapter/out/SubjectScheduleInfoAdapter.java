package ml.kalanblowso.teaching.infrastructure.adapter.out;

import ml.kalanblowso.academicstructure.application.port.output.SubjectRepository;
import ml.kalanblowso.teaching.application.port.output.SubjectScheduleInfo;
import ml.kalanblowso.teaching.application.port.output.SubjectScheduleInfoPort;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class SubjectScheduleInfoAdapter implements SubjectScheduleInfoPort {

    private final SubjectRepository subjectRepository;

    public SubjectScheduleInfoAdapter(SubjectRepository subjectRepository) {
        this.subjectRepository = subjectRepository;
    }

    @Override
    public Optional<SubjectScheduleInfo> findById(UUID subjectId) {
        return subjectRepository.findById(subjectId)
                .map(s -> new SubjectScheduleInfo(s.id(), s.etablissementId(), s.actif()));
    }
}
