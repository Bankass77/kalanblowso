package ml.kalanblowso.teaching.application.port.output;

import ml.kalanblowso.teaching.domain.model.TeacherAssignment;

import java.util.Optional;
import java.util.UUID;

/**
 * Port de sortie pour la persistence des affectations enseignants.
 */
public interface TeacherAssignmentRepository {
    Optional<TeacherAssignment> findById(UUID id);
    void save(TeacherAssignment assignment);
}
