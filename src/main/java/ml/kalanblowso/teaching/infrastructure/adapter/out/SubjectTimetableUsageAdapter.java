package ml.kalanblowso.teaching.infrastructure.adapter.out;

import ml.kalanblowso.academicstructure.api.SubjectTimetableUsagePort;
import ml.kalanblowso.teaching.infrastructure.adapter.out.persistence.jpa.repository.TimetableJpaRepository;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Adaptateur cross-module : répond au port d'academicstructure en
 * interrogeant les créneaux (teaching). Sens de dépendance
 * teaching -> academicstructure (pas de cycle).
 */
@Component
public class SubjectTimetableUsageAdapter implements SubjectTimetableUsagePort {

    private final TimetableJpaRepository timetableJpaRepository;

    public SubjectTimetableUsageAdapter(TimetableJpaRepository timetableJpaRepository) {
        this.timetableJpaRepository = timetableJpaRepository;
    }

    @Override
    public boolean isUsedByTimetable(UUID subjectId) {
        return timetableJpaRepository.existsBySubjectId(subjectId);
    }
}
