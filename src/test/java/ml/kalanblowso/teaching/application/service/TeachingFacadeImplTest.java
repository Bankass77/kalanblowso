package ml.kalanblowso.teaching.application.service;

import ml.kalanblowso.teaching.api.TeacherView;
import ml.kalanblowso.teaching.application.port.input.GetDayScheduleUseCase;
import ml.kalanblowso.teaching.application.port.output.TeacherRepository;
import ml.kalanblowso.teaching.domain.model.Teacher;
import ml.kalanblowso.teaching.domain.vo.TeacherId;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TeachingFacadeImplTest {

    @Test
    void shouldFindTeacherById() {
        TeacherRepository repository = mock(TeacherRepository.class);
        GetDayScheduleUseCase schedule = mock(GetDayScheduleUseCase.class);
        TeachingFacadeImpl facade = new TeachingFacadeImpl(repository, schedule);
        TeacherId id = new TeacherId(UUID.randomUUID());
        when(repository.findById(id)).thenReturn(Optional.of(
                new Teacher(id, "Diallo", "Aminata", "a.diallo@example.ml")));

        Optional<TeacherView> view = facade.findTeacher(id);

        assertThat(view).isPresent();
        assertThat(view.get().id()).isEqualTo(id);
        assertThat(view.get().nom()).isEqualTo("Diallo");
        assertThat(view.get().prenoms()).isEqualTo("Aminata");
        assertThat(view.get().email()).isEqualTo("a.diallo@example.ml");
    }

    @Test
    void shouldReturnEmptyForUnknownTeacher() {
        TeacherRepository repository = mock(TeacherRepository.class);
        GetDayScheduleUseCase schedule = mock(GetDayScheduleUseCase.class);
        TeachingFacadeImpl facade = new TeachingFacadeImpl(repository, schedule);
        TeacherId id = new TeacherId(UUID.randomUUID());
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThat(facade.findTeacher(id)).isEmpty();
    }
}
