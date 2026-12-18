package ml.kalanblowso;


import ml.kalanblowso.KalanblowsoApplication;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class ModularityTests {

    private final ApplicationModules modules = ApplicationModules.of(KalanblowsoApplication.class);

    @Test
    void shouldDetectyOrdganizationModule() {

        assertThat(modules.getModuleByName("oranization")).isNotNull();
    }

    @Test
    void shouldRespectModuleBoundaries() {
        modules.verify();
    }

    @Test
    void shouldDisplayDetectedModules() {

        modules.forEach(module -> {
            System.out.println("Module détecté: " + module);
        });
    }
}