package ml.kalanblowso.organization.domain.vo;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AdresseTest {

    @Test
    void shouldCreateAdresseWithAllFields() {
        Adresse adresse = Adresse.of(
                "15 rue de la Paix",
                "Paris",
                "75002",
                "contact@ecole.fr",
                "0142680000",
                "0142680001"
        );

        assertThat(adresse.getRue()).isEqualTo("15 rue de la Paix");
        assertThat(adresse.getVille()).isEqualTo("Paris");
        assertThat(adresse.getCode()).isEqualTo("75002");
        assertThat(adresse.getEmail()).isEqualTo("contact@ecole.fr");
        assertThat(adresse.getPhone()).isEqualTo("0142680000");
        assertThat(adresse.getFax()).isEqualTo("0142680001");
    }

    @Test
    void shouldRejectNullRue() {
        assertThatThrownBy(() -> Adresse.of(null, "Paris", "75002", null, null, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("La rue est obligatoire");
    }

    @Test
    void shouldRejectNullVille() {
        assertThatThrownBy(() -> Adresse.of("15 rue de la Paix", null, "75002", null, null, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("La ville est obligatoire");
    }

    @Test
    void shouldAcceptNullOptionalFields() {
        Adresse adresse = Adresse.of("15 rue de la Paix", "Paris", "75002", null, null, null);

        assertThat(adresse.getEmail()).isNull();
        assertThat(adresse.getPhone()).isNull();
        assertThat(adresse.getFax()).isNull();
    }

    @Test
    void shouldBeEqualForSameFields() {
        Adresse a = Adresse.of("15 rue de la Paix", "Paris", "75002", "a@b.fr", "01", "02");
        Adresse b = Adresse.of("15 rue de la Paix", "Paris", "75002", "a@b.fr", "01", "02");

        assertThat(a).isEqualTo(b);
    }

    @Test
    void shouldNotBeEqualForDifferentFields() {
        Adresse a = Adresse.of("15 rue de la Paix", "Paris", "75002", null, null, null);
        Adresse b = Adresse.of("20 avenue des Champs", "Paris", "75008", null, null, null);

        assertThat(a).isNotEqualTo(b);
    }

    @Test
    void shouldHaveConsistentHashCode() {
        Adresse a = Adresse.of("15 rue de la Paix", "Paris", "75002", null, null, null);

        assertThat(a.hashCode()).isEqualTo(a.hashCode());
    }

    @Test
    void toStringShouldIncludeRueAndVille() {
        Adresse adresse = Adresse.of("15 rue de la Paix", "Paris", "75002", null, null, null);

        assertThat(adresse.toString()).isEqualTo("15 rue de la Paix, Paris 75002");
    }
}
