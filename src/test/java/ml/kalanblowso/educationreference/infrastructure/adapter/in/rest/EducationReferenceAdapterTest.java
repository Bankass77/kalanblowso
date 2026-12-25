package ml.kalanblowso.educationreference.infrastructure.adapter.in.rest;

import ml.kalanblowso.educationreference.application.usecases.EducationReferenceUseCase;
import ml.kalanblowso.educationreference.api.StudyLevelView;
import ml.kalanblowso.educationreference.domain.vo.ReferenceId;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class EducationReferenceAdapterTest {

    private final EducationReferenceUseCase useCase = mock(EducationReferenceUseCase.class);
    private final EducationReferenceAdapter adapter = new EducationReferenceAdapter(useCase);

    private static final UUID ID_1 = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Test
    void getStudyLevelShouldReturn200AndView() {
        StudyLevelView view = new StudyLevelView(ID_1, "6e annee", 6, true);
        when(useCase.findStudyLevel(any(ReferenceId.class))).thenReturn(view);

        ResponseEntity<StudyLevelView> response = adapter.getStudyLevel(new ReferenceId(ID_1));

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody().libelle()).isEqualTo("6e annee");
    }
}
