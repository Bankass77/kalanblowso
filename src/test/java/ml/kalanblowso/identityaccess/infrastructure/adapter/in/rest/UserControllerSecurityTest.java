package ml.kalanblowso.identityaccess.infrastructure.adapter.in.rest;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;

import ml.kalanblowso.identityaccess.application.command.UpdateUserCmd;

class UserControllerSecurityTest {

    @Test
    void listerUtilisateursRequiresAdminRole() throws Exception {
        Method method = UserController.class.getMethod("listerUtilisateurs");
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
        assertThat(preAuthorize.value()).contains("hasRole('ADMIN')");
    }

    @Test
    void creerUtilisateurRequiresAdminRole() throws Exception {
        Method method = UserController.class.getMethod("creer", ml.kalanblowso.identityaccess.application.command.CreateUserCmd.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
        assertThat(preAuthorize.value()).contains("hasRole('ADMIN')");
    }

    @Test
    void modifierUtilisateurRequiresAdminRole() throws Exception {
        Method method = UserController.class.getMethod("modifierUtilisateur", UUID.class, UpdateUserCmd.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
        assertThat(preAuthorize.value()).contains("hasRole('ADMIN')");
    }

    @Test
    void supprimerUtilisateurRequiresAdminRole() throws Exception {
        Method method = UserController.class.getMethod("supprimerUtilisateur", UUID.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
        assertThat(preAuthorize.value()).contains("hasRole('ADMIN')");
    }
}
