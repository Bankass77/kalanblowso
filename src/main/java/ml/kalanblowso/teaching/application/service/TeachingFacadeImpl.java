package ml.kalanblowso.teaching.application.service;

import ml.kalanblowso.teaching.api.TeacherView;
import ml.kalanblowso.teaching.api.TeachingFacade;
import ml.kalanblowso.teaching.api.TimetableSlotView;
import ml.kalanblowso.teaching.application.port.input.GetDayScheduleUseCase;
import ml.kalanblowso.teaching.application.port.output.TeacherRepository;
import ml.kalanblowso.teaching.domain.vo.TeacherId;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class TeachingFacadeImpl implements TeachingFacade {

    private final TeacherRepository teacherRepository;
    private final GetDayScheduleUseCase getDayScheduleUseCase;

    public TeachingFacadeImpl(TeacherRepository teacherRepository,
                              GetDayScheduleUseCase getDayScheduleUseCase) {
        this.teacherRepository = teacherRepository;
        this.getDayScheduleUseCase = getDayScheduleUseCase;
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

    @Override
    public List<TeacherView> findAllTeachers() {
        return teacherRepository.findAll().stream()
                .map(t -> new TeacherView(t.id(), t.nom(), t.prenoms(), t.email()))
                .toList();
    }

    @Override
    public List<TimetableSlotView> getDaySchedule(UUID classId, LocalDate date) {
        return getDayScheduleUseCase.getDaySchedule(classId, date);
    }
}
