package ml.kalanblowso.teaching.application.port.output;

import ml.kalanblowso.teaching.domain.model.Teacher;
import ml.kalanblowso.teaching.domain.vo.TeacherId;

import java.util.List;
import java.util.Optional;

/**
 * Port de sortie pour la persistence des enseignants.
 */
public interface TeacherRepository {
    Optional<Teacher> findById(TeacherId id);
    boolean existsById(TeacherId id);
    void save(Teacher teacher);
    List<Teacher> findAll();
}
