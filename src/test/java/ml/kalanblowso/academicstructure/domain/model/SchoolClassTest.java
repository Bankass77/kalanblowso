package ml.kalanblowso.academicstructure.domain.model;

import ml.kalanblowso.academicstructure.domain.vo.SchoolClassId;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SchoolClassTest {

    @Test
    void devraitRejeterEtablissementNul() {
        assertThatThrownBy(() -> new SchoolClass(
                new SchoolClassId(UUID.randomUUID()), null, "6A", 6, true, "2025-2026"
        ))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("L'etablissement");
    }

    @Test
    void devraitCreerClasseValide() {
        SchoolClassId id = new SchoolClassId(UUID.randomUUID());
        SchoolClass classe = new SchoolClass(
                id, new UUID(0, 0), "6A", 6, true, "2025-2026"
        );

        assertThat(classe.id()).isEqualTo(id);
        assertThat(classe.codeClasse()).isEqualTo("6A");
        assertThat(classe.niveauOrdre()).isEqualTo(6);
        assertThat(classe.actif()).isTrue();
    }
}
