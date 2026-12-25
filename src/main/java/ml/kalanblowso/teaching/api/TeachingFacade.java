package ml.kalanblowso.teaching.api;

import ml.kalanblowso.teaching.domain.vo.TeacherId;

import java.util.Optional;

public interface TeachingFacade {
    Optional<TeacherView> findTeacher(TeacherId id);
}
