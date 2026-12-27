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
                ID, null, "6A", 6, true, UUID.fromString("11111111-1111-1111-1111-111111111002"), 30, null
        ))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("L'etablissement");
    }

    @Test
    void devraitCreerClasseValide() {

        SchoolClass classe = new SchoolClass(
                ID, new UUID(0, 0), "6A", 6, true, UUID.fromString("11111111-1111-1111-1111-111111111002"), 30, null
        );

        assertThat(classe.id()).isEqualTo(ID);
        assertThat(classe.codeClasse()).isEqualTo("6A");
        assertThat(classe.niveauOrdre()).isEqualTo(6);
        assertThat(classe.actif()).isTrue();
    }

    @Test
    void devraitRejeterCapaciteNegative() {
        assertThatThrownBy(() -> new SchoolClass(
                ID, new UUID(0, 0), "6A", 6, true, UUID.fromString("11111111-1111-1111-1111-111111111002"), -1, null
        )).isInstanceOf(IllegalArgumentException.class)
         .hasMessageContaining("capacité");
    }

    @Test
    void devraitRejeterCapaciteNulle() {
        assertThatThrownBy(() -> new SchoolClass(
                ID, new UUID(0, 0), "6A", 6, true, UUID.fromString("11111111-1111-1111-1111-111111111002"), null, null
        )).isInstanceOf(NullPointerException.class)
         .hasMessageContaining("capacité");
    }

    @Test
    void aDeLaPlace_respectsCapacity() {
        SchoolClass classe = new SchoolClass(ID, new UUID(0, 0), "6A", 6, true, UUID.fromString("11111111-1111-1111-1111-111111111002"), 2, null);
        assertThat(classe.aDeLaPlace(1)).isTrue();
        assertThat(classe.aDeLaPlace(2)).isFalse();
        assertThat(classe.aDeLaPlace(3)).isFalse();
    }
}
