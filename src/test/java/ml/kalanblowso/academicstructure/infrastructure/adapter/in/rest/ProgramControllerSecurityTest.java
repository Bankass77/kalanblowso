package ml.kalanblowso.academicstructure.infrastructure.adapter.in.rest;

import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ProgramControllerSecurityTest {

    @Test
    void listPrograms_adminEtEnseignantSeulement() throws Exception {
        Method m = ProgramController.class.getMethod("list", String.class);
        PreAuthorize p = m.getAnnotation(PreAuthorize.class);
        assertThat(p).isNotNull();
        assertThat(p.value()).contains("hasRole('ADMIN')");
        assertThat(p.value()).contains("hasRole('ENSEIGNANT')");
        assertThat(p.value()).doesNotContain("VIE_SCOLAIRE").doesNotContain("ELEVE").doesNotContain("PARENT");
    }

    @Test
    void createProgram_adminOnly() throws Exception {
        Method m = ProgramController.class.getMethod("create", Map.class);
        PreAuthorize p = m.getAnnotation(PreAuthorize.class);
        assertThat(p).isNotNull();
        assertThat(p.value()).isEqualTo("hasRole('ADMIN')");
    }

    @Test
    void updateProgram_adminOnly() throws Exception {
        Method m = ProgramController.class.getMethod("update", UUID.class, Map.class);
        PreAuthorize p = m.getAnnotation(PreAuthorize.class);
        assertThat(p.value()).isEqualTo("hasRole('ADMIN')");
    }

    @Test
    void deleteProgram_adminOnly() throws Exception {
        Method m = ProgramController.class.getMethod("delete", UUID.class);
        PreAuthorize p = m.getAnnotation(PreAuthorize.class);
        assertThat(p.value()).isEqualTo("hasRole('ADMIN')");
    }

    @Test
    void listLevels_adminEtEnseignantSeulement() throws Exception {
        Method m = ProgramController.class.getMethod("listLevels", UUID.class);
        PreAuthorize p = m.getAnnotation(PreAuthorize.class);
        assertThat(p.value()).contains("hasRole('ADMIN')").contains("hasRole('ENSEIGNANT')")
                .doesNotContain("VIE_SCOLAIRE").doesNotContain("ELEVE").doesNotContain("PARENT");
    }

    @Test
    void createLevel_adminOnly() throws Exception {
        Method m = ProgramController.class.getMethod("createLevel", UUID.class, Map.class);
        assertThat(m.getAnnotation(PreAuthorize.class).value()).isEqualTo("hasRole('ADMIN')");
    }

    @Test
    void updateLevel_adminOnly() throws Exception {
        Method m = ProgramController.class.getMethod("updateLevel", UUID.class, UUID.class, Map.class);
        assertThat(m.getAnnotation(PreAuthorize.class).value()).isEqualTo("hasRole('ADMIN')");
    }

    @Test
    void deleteLevel_adminOnly() throws Exception {
        Method m = ProgramController.class.getMethod("deleteLevel", UUID.class, UUID.class);
        assertThat(m.getAnnotation(PreAuthorize.class).value()).isEqualTo("hasRole('ADMIN')");
    }
}
