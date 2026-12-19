package ml.kalanblowso.organization.domain.vo;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TitreTest {

    @Test
    void shouldAcceptValidTitle() {
        Titre titre = Titre.of("Directeur");

        assertThat(titre.getNom()).isEqualTo("Directeur");
    }

    @Test
    void shouldRejectBlankName() {
        assertThatThrownBy(() -> Titre.of("   "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Le nom est obligatoire");
    }

    @Test
    void shouldRejectNullName() {
        assertThatThrownBy(() -> Titre.of(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Le nom est obligatoire");
    }

    @Test
    void shouldRejectNameLongerThan130Characters() {
        String tropLong = "A".repeat(131);

        assertThatThrownBy(() -> Titre.of(tropLong))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("dépasse le maximum autorisé");
    }

    @Test
    void shouldAcceptNameExactly130Characters() {
        String exactement130 = "A".repeat(130);

        Titre titre = Titre.of(exactement130);

        assertThat(titre.getNom()).isEqualTo(exactement130);
    }

    @Test
    void toStringShouldReturnNom() {
        Titre titre = Titre.of("Directeur");

        assertThat(titre.toString()).isEqualTo("Directeur");
    }

    @Test
    void shouldBeEqualForSameNom() {
        assertThat(Titre.of("Directeur")).isEqualTo(Titre.of("Directeur"));
    }

    @Test
    void shouldNotBeEqualForDifferentNom() {
        assertThat(Titre.of("Directeur")).isNotEqualTo(Titre.of("Professeur"));
    }

    @Test
    void shouldHaveConsistentHashCode() {
        assertThat(Titre.of("Directeur").hashCode())
                .isEqualTo(Titre.of("Directeur").hashCode());
    }
}
