package ml.kalanblowso.identityaccess.adapter.in.web.bff;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BffControllerTest {

    @Test
    void sanitizeReturnTo_acceptsOnlyInternalPaths() {
        // chemins internes acceptés
        assertThat(BffController.sanitizeReturnTo("/")).isEqualTo("/");
        assertThat(BffController.sanitizeReturnTo("/users")).isEqualTo("/users");
        assertThat(BffController.sanitizeReturnTo("/users?id=1&x=2")).isEqualTo("/users?id=1&x=2");
        assertThat(BffController.sanitizeReturnTo("/%5csite")).isEqualTo("/%5csite");

        // refusés -> fallback "/"
        assertThat(BffController.sanitizeReturnTo(null)).isEqualTo("/");
        assertThat(BffController.sanitizeReturnTo("")).isEqualTo("/");
        assertThat(BffController.sanitizeReturnTo("https://evil.com")).isEqualTo("/");
        assertThat(BffController.sanitizeReturnTo("http://evil.com")).isEqualTo("/");
        assertThat(BffController.sanitizeReturnTo("//site")).isEqualTo("/");
        assertThat(BffController.sanitizeReturnTo("/\\site")).isEqualTo("/");
        assertThat(BffController.sanitizeReturnTo("/\t/evil.com")).isEqualTo("/");
        assertThat(BffController.sanitizeReturnTo("/\n/evil.com")).isEqualTo("/");
        assertThat(BffController.sanitizeReturnTo("/\\evil.com")).isEqualTo("/");
    }
}
