package ml.kalanblowso.studentregistry.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;

class SexeTest {
    @Test
    void ofNullable_defaultsToNonRenseigne() {
        assertThat(Sexe.ofNullable(null)).isEqualTo(Sexe.NON_RENSEIGNE);
        assertThat(Sexe.ofNullable("")).isEqualTo(Sexe.NON_RENSEIGNE);
        assertThat(Sexe.ofNullable("x")).isEqualTo(Sexe.NON_RENSEIGNE);
    }

    @Test
    void ofNullable_mapsValues() {
        assertThat(Sexe.ofNullable("F")).isEqualTo(Sexe.F);
        assertThat(Sexe.ofNullable("M")).isEqualTo(Sexe.M);
    }
}
