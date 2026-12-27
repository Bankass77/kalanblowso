package ml.kalanblowso.academicstructure.infrastructure.adapter.in.rest;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;

class AcademicStructureAdapterSecurityTest {

    @Test
    void listeClassesRequiresAuthenticatedRole() throws Exception {
        Method method = AcademicStructureAdapter.class.getMethod("listeClasses", String.class, UUID.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
    }

    @Test
    void getSchoolClassRequiresAuthenticatedRole() throws Exception {
        Method method = AcademicStructureAdapter.class.getMethod("getSchoolClass", String.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
    }
}
