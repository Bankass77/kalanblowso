package ml.kalanblowso.academicstructure.infrastructure.adapter.in.rest;

import ml.kalanblowso.academicstructure.application.port.output.SchoolClassRepository;
import ml.kalanblowso.academicstructure.domain.model.SchoolClass;
import ml.kalanblowso.academicstructure.domain.vo.SchoolClassId;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class AcademicStructureControllerTest {

    private static final UUID ETABLISSEMENT_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");

    private final SchoolClassRepository repository = mock(SchoolClassRepository.class);
    private final AcademicStructureAdapter adapter = new AcademicStructureAdapter(repository);

    private static SchoolClass uneClasse() {
        return new SchoolClass(
                new SchoolClassId(UUID.fromString("11111111-1111-1111-1111-111111111111")),
                ETABLISSEMENT_ID, "6A", 6, true, "2025-2026"
        );
    }

    @Test
    void shouldListClassesByEstablishmentAndYear() {
        // given une classe de l'etablissement
        when(repository.findByEtablissementId(ETABLISSEMENT_ID)).thenReturn(List.of(uneClasse()));

        // when GET /api/school-classes?establishment=...&year=...
        var response = adapter.listeClasses(ETABLISSEMENT_ID.toString(), "2025-2026");

        // then 200 avec la liste
        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().get(0).codeClasse()).isEqualTo("6A");
        assertThat(response.getBody().get(0).anneeScolaire()).isEqualTo("2025-2026");
        verify(repository).findByEtablissementId(ETABLISSEMENT_ID);
    }

    @Test
    void shouldReturn404WhenClassUnknown() {
        // given aucun etablissement ne correspond
        when(repository.findById(any(SchoolClassId.class))).thenReturn(Optional.empty());

        // when GET /api/school-classes/{id}
        var response = adapter.getSchoolClass("11111111-1111-1111-1111-111111111111");

        // then 404
        assertThat(response.getStatusCode().value()).isEqualTo(404);
    }

    @Test
    void shouldReturnSchoolClassById() {
        // given une classe existante
        SchoolClass classe = uneClasse();
        when(repository.findById(classe.id())).thenReturn(Optional.of(classe));

        // when GET /api/school-classes/{id}
        var response = adapter.getSchoolClass(classe.id().getId().toString());

        // then 200 avec la vue
        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody().id()).isEqualTo(classe.id());
        assertThat(response.getBody().codeClasse()).isEqualTo("6A");
    }
}
