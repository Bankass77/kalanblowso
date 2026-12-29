package ml.kalanblowso.academicstructure.infrastructure.adapter.in.rest;

import ml.kalanblowso.academicstructure.application.usecases.ConfigureProgramUseCase;
import ml.kalanblowso.academicstructure.domain.model.Program;
import ml.kalanblowso.academicstructure.domain.model.ProgramLevel;
import ml.kalanblowso.academicstructure.domain.vo.ProgramId;
import ml.kalanblowso.academicstructure.api.EstablishmentAccessPort;
import ml.kalanblowso.academicstructure.api.CurrentAccountIdResolver;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class ProgramControllerTest {

    private final ConfigureProgramUseCase useCase = mock(ConfigureProgramUseCase.class);
    private final EstablishmentAccessPort perimeterApi = mock(EstablishmentAccessPort.class);
    private final CurrentAccountIdResolver accountIdResolver = mock(CurrentAccountIdResolver.class);
    private final ProgramController controller = new ProgramController(useCase, perimeterApi, accountIdResolver);

    @BeforeEach
    void setUp() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("11111111-1111-1111-1111-111111111060", null, List.of()));
        when(accountIdResolver.currentAccountId()).thenReturn(UUID.fromString("11111111-1111-1111-1111-111111111060"));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void listPrograms_retourneListe() {
        UUID etab = UUID.randomUUID();
        when(useCase.listerProgrammes(etab.toString())).thenReturn(List.of(
                new Program(new ProgramId(UUID.randomUUID()), "COLLEGE", "Collège", etab.toString(), true)));
        var res = controller.list(etab.toString());
        assertThat(res.getStatusCode().value()).isEqualTo(200);
        assertThat(res.getBody()).hasSize(1);
        assertThat(res.getBody().get(0).get("code")).isEqualTo("COLLEGE");
        verify(perimeterApi).assertCanAccess(UUID.fromString("11111111-1111-1111-1111-111111111060"), etab.toString());
    }

    @Test
    void createProgram_retourne201() {
        UUID id = UUID.randomUUID();
        when(useCase.creerProgramme(any())).thenReturn(new ProgramId(id));
        var res = controller.create(Map.of("etablissementId", "etab-1", "code", "C", "nom", "College"));
        assertThat(res.getStatusCode().value()).isEqualTo(201);
        assertThat(res.getBody().get("id")).isEqualTo(id.toString());
    }

    @Test
    void deleteLevel_utilise_retourne409() {
        UUID programId = UUID.randomUUID();
        UUID levelId = UUID.randomUUID();
        String etab = "11111111-1111-1111-1111-111111111001";
        when(useCase.getProgramme(programId)).thenReturn(new Program(new ProgramId(programId), "C", "College", etab, true));
        doThrow(new DataIntegrityViolationException("FK")).when(useCase).supprimerNiveau(programId, levelId);

        var res = controller.deleteLevel(programId, levelId);

        assertThat(res.getStatusCode().value()).isEqualTo(409);
    }

    @Test
    void deleteProgram_avecNiveauxUtilises_retourne409() {
        UUID programId = UUID.randomUUID();
        String etab = "11111111-1111-1111-1111-111111111001";
        when(useCase.getProgramme(programId)).thenReturn(new Program(new ProgramId(programId), "C", "College", etab, true));
        doThrow(new IllegalStateException("niveaux rattachés")).when(useCase).supprimerProgramme(programId);

        var res = controller.delete(programId);

        assertThat(res.getStatusCode().value()).isEqualTo(409);
    }

    @Test
    void deleteProgram_contrainteDb_retourne409() {
        UUID programId = UUID.randomUUID();
        String etab = "11111111-1111-1111-1111-111111111001";
        when(useCase.getProgramme(programId)).thenReturn(new Program(new ProgramId(programId), "C", "College", etab, true));
        doThrow(new DataIntegrityViolationException("FK")).when(useCase).supprimerProgramme(programId);

        var res = controller.delete(programId);

        assertThat(res.getStatusCode().value()).isEqualTo(409);
    }

    @Test
    void listLevels_retourneListe() {
        UUID programId = UUID.randomUUID();
        String etab = "11111111-1111-1111-1111-111111111001";
        when(useCase.getProgramme(programId)).thenReturn(new Program(new ProgramId(programId), "C", "College", etab, true));
        when(useCase.listerNiveaux(programId)).thenReturn(List.of(
                new ProgramLevel(UUID.randomUUID(), new ProgramId(programId), "3e", 3, true)));
        var res = controller.listLevels(programId);
        assertThat(res.getStatusCode().value()).isEqualTo(200);
        assertThat(res.getBody().get(0).get("ordre")).isEqualTo(3);
    }
}
