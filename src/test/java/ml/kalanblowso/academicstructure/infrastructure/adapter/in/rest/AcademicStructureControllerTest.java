package ml.kalanblowso.academicstructure.infrastructure.adapter.in.rest;

import ml.kalanblowso.academicstructure.application.port.output.SubjectRepository;
import jakarta.persistence.EntityManager;
import ml.kalanblowso.academicstructure.application.usecases.SchoolClassQueryUseCase;
import ml.kalanblowso.academicstructure.domain.model.SchoolClass;
import ml.kalanblowso.academicstructure.domain.vo.SchoolClassId;
import ml.kalanblowso.academicstructure.api.EstablishmentAccessPort;
import ml.kalanblowso.academicstructure.api.CurrentAccountIdResolver;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class AcademicStructureControllerTest {

    private static final UUID ETABLISSEMENT_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");

    private final SchoolClassQueryUseCase queryUseCase = mock(SchoolClassQueryUseCase.class);
    private final EstablishmentAccessPort perimeterApi = mock(EstablishmentAccessPort.class);
    private final SubjectRepository subjectRepository = mock(SubjectRepository.class);
    private final EntityManager entityManager = mock(EntityManager.class);
    private final CurrentAccountIdResolver accountIdResolver = mock(CurrentAccountIdResolver.class);
    private final AcademicStructureAdapter adapter = new AcademicStructureAdapter(queryUseCase, perimeterApi, subjectRepository, entityManager, accountIdResolver);

    @BeforeEach
    void setUp() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("11111111-1111-1111-1111-111111111060", null, List.of()));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private static SchoolClass uneClasse() {
        return new SchoolClass(
                new SchoolClassId(UUID.fromString("11111111-1111-1111-1111-111111111111")),
                ETABLISSEMENT_ID, "6A", 6, true, UUID.fromString("11111111-1111-1111-1111-111111111002"), 30, null
        );
    }

    @Test
    void shouldListClassesByEstablishmentAndYear() {
        when(queryUseCase.findClassesByEtablissement(ETABLISSEMENT_ID, UUID.fromString("11111111-1111-1111-1111-111111111002"))).thenReturn(List.of(uneClasse()));

        var response = adapter.listeClasses(ETABLISSEMENT_ID.toString(), UUID.fromString("11111111-1111-1111-1111-111111111002"));

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().get(0).codeClasse()).isEqualTo("6A");
        assertThat(response.getBody().get(0).schoolYearId()).isEqualTo(UUID.fromString("11111111-1111-1111-1111-111111111002"));
        verify(queryUseCase).findClassesByEtablissement(ETABLISSEMENT_ID, UUID.fromString("11111111-1111-1111-1111-111111111002"));
        verify(perimeterApi).assertCanAccess(any(), eq(ETABLISSEMENT_ID.toString()));
    }

    @Test
    void shouldReturn404WhenClassUnknown() {
        when(queryUseCase.findSchoolClass(any(SchoolClassId.class))).thenReturn(Optional.empty());

        var response = adapter.getSchoolClass("11111111-1111-1111-1111-111111111111");

        assertThat(response.getStatusCode().value()).isEqualTo(404);
    }

    @Test
    void shouldReturnSchoolClassById() {
        SchoolClass classe = uneClasse();
        when(queryUseCase.findSchoolClass(classe.id())).thenReturn(Optional.of(classe));

        var response = adapter.getSchoolClass(classe.id().getId().toString());
        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody().id()).isEqualTo(classe.id());
        assertThat(response.getBody().codeClasse()).isEqualTo("6A");
    }
}
