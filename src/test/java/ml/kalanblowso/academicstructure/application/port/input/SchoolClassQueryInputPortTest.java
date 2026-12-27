package ml.kalanblowso.academicstructure.application.port.input;

import ml.kalanblowso.academicstructure.application.port.output.SchoolClassRepository;
import ml.kalanblowso.academicstructure.domain.model.SchoolClass;
import ml.kalanblowso.academicstructure.domain.vo.SchoolClassId;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SchoolClassQueryInputPortTest {

    private static final UUID ETABLISSEMENT_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");

    private final SchoolClassRepository repository = mock(SchoolClassRepository.class);
    private final SchoolClassQueryInputPort port = new SchoolClassQueryInputPort(repository);

    @Test
    void shouldDelegateFindById() {
        SchoolClassId id = new SchoolClassId(UUID.fromString("11111111-1111-1111-1111-111111111111"));
        SchoolClass classe = new SchoolClass(id, ETABLISSEMENT_ID, "6A", 6, true, UUID.fromString("11111111-1111-1111-1111-111111111002"), 30, null);
        when(repository.findById(id)).thenReturn(Optional.of(classe));

        Optional<SchoolClass> result = port.findSchoolClass(id);

        assertThat(result).contains(classe);
        verify(repository).findById(id);
    }

    @Test
    void shouldFilterClassesBySchoolYear() {
        SchoolClass classe2025 = new SchoolClass(
                new SchoolClassId(UUID.fromString("11111111-1111-1111-1111-111111111111")),
                ETABLISSEMENT_ID, "6A", 6, true, UUID.fromString("11111111-1111-1111-1111-111111111002"), 30, null);
        SchoolClass classe2024 = new SchoolClass(
                new SchoolClassId(UUID.fromString("22222222-2222-2222-2222-222222222222")),
                ETABLISSEMENT_ID, "6A", 6, true, UUID.fromString("11111111-1111-1111-1111-111111111003"), 30, null);
        when(repository.findByEtablissementId(ETABLISSEMENT_ID)).thenReturn(List.of(classe2025, classe2024));

        List<SchoolClass> result = port.findClassesByEtablissement(ETABLISSEMENT_ID, UUID.fromString("11111111-1111-1111-1111-111111111002"));

        assertThat(result).containsExactly(classe2025);
        verify(repository).findByEtablissementId(ETABLISSEMENT_ID);
    }
}
