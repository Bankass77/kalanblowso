package ml.kalanblowso.teaching.application.port.output;

import ml.kalanblowso.teaching.domain.model.TeacherAssignment;
import ml.kalanblowso.teaching.domain.vo.TeacherId;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Port de sortie pour la persistence des affectations enseignants.
 */
public interface TeacherAssignmentRepository {
    Optional<TeacherAssignment> findById(UUID id);
    void save(TeacherAssignment assignment);
    List<TeacherAssignment> findByTeacherIdAndPeriod(TeacherId teacherId, String period);
}
