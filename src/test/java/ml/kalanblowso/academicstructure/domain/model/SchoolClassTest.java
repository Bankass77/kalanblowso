package ml.kalanblowso.academicstructure.domain.model;

import ml.kalanblowso.academicstructure.domain.vo.SchoolClassId;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SchoolClassTest {

    private static final SchoolClassId ID = new SchoolClassId(UUID.randomUUID());
    @Test
    void devraitRejeterEtablissementNul() {

        assertThatThrownBy(() -> new SchoolClass(
                ID, null, "6A", 6, true, "2025-2026"
        ))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("L'etablissement");
    }

    @Test
    void devraitCreerClasseValide() {

        SchoolClass classe = new SchoolClass(
                ID, new UUID(0, 0), "6A", 6, true, "2025-2026"
        );

        assertThat(classe.id()).isEqualTo(ID);
        assertThat(classe.codeClasse()).isEqualTo("6A");
        assertThat(classe.niveauOrdre()).isEqualTo(6);
        assertThat(classe.actif()).isTrue();
    }
}
