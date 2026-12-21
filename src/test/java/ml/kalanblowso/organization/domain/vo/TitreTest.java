package ml.kalanblowso.organization.domain.vo;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TitreTest {

    @Test
    void shouldAcceptValidTitle() {
        Titre titre = new Titre("Directeur");

        assertThat(titre.nom()).isEqualTo("Directeur");
    }

    @Test
    void shouldRejectBlankName() {
        assertThatThrownBy(() -> new Titre("   "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Le nom est obligatoire");
    }

    @Test
    void shouldRejectNullName() {
        assertThatThrownBy(() -> new Titre(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Le nom est obligatoire");
    }

    @Test
    void shouldRejectNameLongerThan130Characters() {
        String tropLong = "A".repeat(131);

        assertThatThrownBy(() -> new Titre(tropLong))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("dépasse le maximum autorisé");
    }

    @Test
    void shouldAcceptNameExactly130Characters() {
        String exactement130 = "A".repeat(130);

        Titre titre = new Titre(exactement130);

        assertThat(titre.nom()).isEqualTo(exactement130);
    }

    @Test
    void toStringShouldReturnNom() {
        Titre titre = new Titre("Directeur");

        assertThat(titre.toString()).hasToString("Directeur");
    }

    @Test
    void shouldBeEqualForSameNom() {
        assertThat(new Titre("Directeur")).isEqualTo(new Titre("Directeur"));
    }

    @Test
    void shouldNotBeEqualForDifferentNom() {
        assertThat(new Titre("Directeur")).isNotEqualTo(new Titre("Professeur"));
    }

    @Test
    void shouldHaveConsistentHashCode() {
        assertThat(new Titre("Directeur").hashCode())
                .hasSameHashCodeAs(new Titre("Directeur").hashCode());
    }
}
