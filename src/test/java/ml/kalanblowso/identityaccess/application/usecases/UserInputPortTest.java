package ml.kalanblowso.identityaccess.application.usecases;

import ml.kalanblowso.identityaccess.application.command.AssignRoleCmd;
import ml.kalanblowso.identityaccess.application.command.CreateUserCmd;
import ml.kalanblowso.identityaccess.application.port.input.UserInputPort;
import ml.kalanblowso.identityaccess.application.port.output.RoleOutputPort;
import ml.kalanblowso.identityaccess.application.port.output.UserOutputPort;
import ml.kalanblowso.identityaccess.domain.model.User;
import ml.kalanblowso.identityaccess.domain.model.Role;
import ml.kalanblowso.identityaccess.domain.vo.RoleId;
import ml.kalanblowso.identityaccess.domain.vo.UserId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateUserServiceTest {

    @Mock
    private UserOutputPort userOutputPort;

    @Mock
    private RoleOutputPort roleOutputPort;

    @InjectMocks
    private UserInputPort userInputPort;

    @Test
    void devraitRejeterLoginDuplique() {
        when(userOutputPort.existsByLogin("alice")).thenReturn(true);

        CreateUserCmd cmd = new CreateUserCmd("alice", "hash", UUID.randomUUID(), "creation", "CREATE");

        assertThatThrownBy(() -> userInputPort.creerUtilisateur(cmd))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("existe deja");

        verify(userOutputPort, never()).save(any());
    }

    @Test
    void devraitCreerUtilisateurValide() {
        when(userOutputPort.existsByLogin("bob")).thenReturn(false);

        CreateUserCmd cmd = new CreateUserCmd("bob", "hash", UUID.randomUUID(), "creation", "CREATE");

        UserId result = userInputPort.creerUtilisateur(cmd);

        assertThat(result).isNotNull();
        verify(userOutputPort, times(1)).save(any(User.class));
    }

    @Test
    void devraitRejeterAssignerRoleAUtilisateurInexistant() {
        when(userOutputPort.findById(any(UserId.class))).thenReturn(Optional.empty());

        AssignRoleCmd cmd = new AssignRoleCmd(
                new UserId(UUID.randomUUID()), new RoleId(UUID.randomUUID()),
                "etablissement", "E1", UUID.randomUUID(), "creation", "CREATE"
        );

        assertThatThrownBy(() -> userInputPort.assignerRole(cmd))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Utilisateur introuvable");
    }

    @Test
    void devraitRejeterAssignerRoleARoleInexistante() {
        UserId userId = new UserId(UUID.randomUUID());
        when(userOutputPort.findById(userId)).thenReturn(Optional.of(new User(userId, "alice", "hash", true)));
        when(roleOutputPort.findById(any(RoleId.class))).thenReturn(Optional.empty());

        AssignRoleCmd cmd = new AssignRoleCmd(
                userId, new RoleId(UUID.randomUUID()),
                "etablissement", "E1", UUID.randomUUID(), "creation", "CREATE"
        );

        assertThatThrownBy(() -> userInputPort.assignerRole(cmd))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Role introuvable");
    }

    @Test
    void devraitAssignerRoleQuandUtilisateurEtRoleExistent() {
        UserId userId = new UserId(UUID.randomUUID());
        RoleId roleId = new RoleId(UUID.randomUUID());
        when(userOutputPort.findById(userId)).thenReturn(Optional.of(new User(userId, "alice", "hash", true)));
        when(roleOutputPort.findById(roleId)).thenReturn(Optional.of(
                new Role(roleId, "ENSEIGNANT", "Enseignant", false, true)
        ));

        AssignRoleCmd cmd = new AssignRoleCmd(
                userId, roleId, "etablissement", "E1", UUID.randomUUID(), "creation", "CREATE"
        );

        userInputPort.assignerRole(cmd);

        verify(userOutputPort, times(1)).findById(userId);
        verify(roleOutputPort, times(1)).findById(roleId);
    }
}
