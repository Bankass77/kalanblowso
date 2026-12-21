package ml.kalanblowso.studentregistry.infrastructure.adapter.in.rest;

import ml.kalanblowso.studentregistry.application.usecases.StudentRegistryUseCase;
import ml.kalanblowso.studentregistry.domain.vo.LearnerId;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class StudentRegistryAdapterTest {

    private final StudentRegistryUseCase useCase = mock(StudentRegistryUseCase.class);
    private final StudentRegistryAdapter adapter = new StudentRegistryAdapter(useCase);

    private static final UUID ID_1 = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Test
    void creerLearnerShouldReturn201AndId() {
        ml.kalanblowso.studentregistry.application.command.CreateLearnerCmd cmd =
                new ml.kalanblowso.studentregistry.application.command.CreateLearnerCmd(
                        UUID.randomUUID(), "MAT-001", true, UUID.randomUUID(), "creation", "CREATE"
                );
        when(useCase.creerLearner(any(ml.kalanblowso.studentregistry.application.command.CreateLearnerCmd.class)))
                .thenReturn(new LearnerId(ID_1));

        ResponseEntity<LearnerId> response = adapter.creerLearner(cmd);

        assertThat(response.getStatusCode().value()).isEqualTo(201);
        assertThat(response.getBody()).isEqualTo(new LearnerId(ID_1));
        verify(useCase).creerLearner(any(ml.kalanblowso.studentregistry.application.command.CreateLearnerCmd.class));
    }
}
