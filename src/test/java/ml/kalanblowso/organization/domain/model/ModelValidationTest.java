package ml.kalanblowso.organization.domain.model;

import ml.kalanblowso.organization.domain.vo.Id;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ModelValidationTest {

    private static final UUID UUID_OK = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Test
    void requiredIdShouldReturnIdWhenNotNull() {
        Id id = ModelValidation.requiredId(new Id(UUID_OK), "Le champ");
        assertThat(id).isEqualTo(new Id(UUID_OK));
    }

    @Test
    void requiredIdShouldThrowWhenNull() {
        assertThatThrownBy(() -> ModelValidation.requiredId(null, "Le champ"))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Le champ");
    }

    @Test
    void requiredTextShouldTrimAndReturn() {
        assertThat(ModelValidation.requiredText("  bonjour  ", "Le champ")).isEqualTo("bonjour");
    }

    @Test
    void requiredTextShouldThrowWhenBlank() {
        assertThatThrownBy(() -> ModelValidation.requiredText("   ", "Le champ"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("est obligatoire");
    }

    @Test
    void requiredTextShouldThrowWhenNull() {
        assertThatThrownBy(() -> ModelValidation.requiredText(null, "Le champ"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("est obligatoire");
    }

    @Test
    void optionalTextShouldReturnNullWhenBlank() {
        assertThat(ModelValidation.optionalText(null)).isNull();
        assertThat(ModelValidation.optionalText("   ")).isNull();
    }

    @Test
    void optionalTextShouldTrimAndReturn() {
        assertThat(ModelValidation.optionalText("  bonjour  ")).isEqualTo("bonjour");
    }

    @Test
    void normalizedNameShouldCollapseWhitespaceAndNormalize() {
        assertThat(ModelValidation.normalizedName("  Jean   Marie  ", "Le nom"))
                .isEqualTo("Jean Marie");
    }

    @Test
    void normalizedNameShouldThrowWhenBlank() {
        assertThatThrownBy(() -> ModelValidation.normalizedName("   ", "Le nom"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void validateCoordinatesShouldAcceptValid() {
        ModelValidation.validateCoordinates(48.8566, 2.3522);
        ModelValidation.validateCoordinates(null, null);
        ModelValidation.validateCoordinates(-90.0, -180.0);
        ModelValidation.validateCoordinates(90.0, 180.0);
    }

    @Test
    void validateCoordinatesShouldThrowWhenOnlyOneSet() {
        assertThatThrownBy(() -> ModelValidation.validateCoordinates(48.8566, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("ensemble");
        assertThatThrownBy(() -> ModelValidation.validateCoordinates(null, 2.3522))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("ensemble");
    }

    @Test
    void validateCoordinatesShouldThrowWhenOutOfRange() {
        assertThatThrownBy(() -> ModelValidation.validateCoordinates(91.0, 0.0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("latitude");
        assertThatThrownBy(() -> ModelValidation.validateCoordinates(0.0, 181.0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("longitude");
    }
}
