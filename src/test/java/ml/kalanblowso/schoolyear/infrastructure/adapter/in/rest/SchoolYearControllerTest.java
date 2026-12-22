package ml.kalanblowso.schoolyear.infrastructure.adapter.in.rest;

import ml.kalanblowso.schoolyear.application.command.OpenSchoolYearCmd;
import ml.kalanblowso.schoolyear.application.port.output.SchoolYearRepository;
import ml.kalanblowso.schoolyear.application.usecases.CloseSchoolYearUseCase;
import ml.kalanblowso.schoolyear.application.usecases.OpenSchoolYearUseCase;
import ml.kalanblowso.schoolyear.domain.model.SchoolYear;
import ml.kalanblowso.schoolyear.domain.vo.SchoolYearId;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class SchoolYearControllerTest {

    private static final UUID ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID ETABLISSEMENT_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");

    private final OpenSchoolYearUseCase openUseCase = mock(OpenSchoolYearUseCase.class);
    private final CloseSchoolYearUseCase closeUseCase = mock(CloseSchoolYearUseCase.class);
    private final SchoolYearRepository repository = mock(SchoolYearRepository.class);
    private final SchoolYearAdapter adapter = new SchoolYearAdapter(openUseCase, closeUseCase, repository);

    private static SchoolYear uneAnnee() {
        return new SchoolYear(
                new SchoolYearId(ID), ETABLISSEMENT_ID, "2024-2025",
                LocalDate.of(2024, 9, 1), LocalDate.of(2024, 12, 20), true, false, List.of()
        );
    }

    @Test
    void shouldOpenSchoolYear() {
        // given une annee fermee
        SchoolYear fermee = uneAnnee().cloturer();
        when(repository.findById(new SchoolYearId(ID))).thenReturn(Optional.of(fermee));

        // when POST /api/school-years/{id}/open
        var response = adapter.open(ID.toString());

        // then 200 et cas d'usage appele
        assertThat(response.getStatusCode().value()).isEqualTo(200);
        verify(openUseCase).ouvrir(new OpenSchoolYearCmd(new SchoolYearId(ID)));
    }

    @Test
    void shouldGetSchoolYearById() {
        // given une annee existante
        when(repository.findById(new SchoolYearId(ID))).thenReturn(Optional.of(uneAnnee()));

        // when GET /api/school-years/{id}
        var response = adapter.getSchoolYear(ID.toString());

        // then 200 avec la vue
        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody().id()).isEqualTo(new SchoolYearId(ID));
        assertThat(response.getBody().libelle()).isEqualTo("2024-2025");
    }

    @Test
    void shouldReturn404WhenSchoolYearUnknown() {
        when(repository.findById(any(SchoolYearId.class))).thenReturn(Optional.empty());

        var response = adapter.getSchoolYear(ID.toString());

        assertThat(response.getStatusCode().value()).isEqualTo(404);
    }
}
