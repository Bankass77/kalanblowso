package ml.kalanblowso.teaching.application.service;

import ml.kalanblowso.teaching.api.TeacherView;
import ml.kalanblowso.teaching.api.TeachingFacade;
import ml.kalanblowso.teaching.application.port.output.TeacherRepository;
import ml.kalanblowso.teaching.domain.vo.TeacherId;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class TeachingFacadeImpl implements TeachingFacade {

    private final TeacherRepository teacherRepository;

    public TeachingFacadeImpl(TeacherRepository teacherRepository) {
        this.teacherRepository = teacherRepository;
    }

    @Override
    public Optional<TeacherView> findTeacher(TeacherId id) {
        return teacherRepository.findById(id)
                .map(teacher -> new TeacherView(
                        teacher.id(),
                        teacher.nom(),
                        teacher.prenoms(),
                        teacher.email()));
    }
}
