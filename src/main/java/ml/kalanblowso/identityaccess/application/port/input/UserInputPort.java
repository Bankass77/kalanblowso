package ml.kalanblowso.identityaccess.application.port.input;

import ml.kalanblowso.identityaccess.application.command.AssignRoleCmd;
import ml.kalanblowso.identityaccess.application.command.CreateUserCmd;
import ml.kalanblowso.identityaccess.application.command.UpdateUserCmd;
import ml.kalanblowso.identityaccess.application.port.output.RoleOutputPort;
import ml.kalanblowso.identityaccess.application.port.output.UserOutputPort;
import ml.kalanblowso.identityaccess.application.usecases.UserUseCase;
import ml.kalanblowso.identityaccess.domain.dto.UserDto;
import ml.kalanblowso.identityaccess.domain.model.User;
import ml.kalanblowso.identityaccess.domain.vo.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static java.util.UUID.randomUUID;

@Transactional
@Service
public class UserInputPort implements UserUseCase {

    private final UserOutputPort userOutputPort;
    private final RoleOutputPort roleOutputPort;

    public UserInputPort(UserOutputPort userOutputPort, RoleOutputPort roleOutputPort) {
        this.userOutputPort = userOutputPort;
        this.roleOutputPort = roleOutputPort;
    }

    @Override
    public void assignerRole(AssignRoleCmd cmd) {
        if (userOutputPort.findById(cmd.userId()).isEmpty()) {
            throw new IllegalArgumentException("Utilisateur introuvable : " + cmd.userId());
        }
        if (roleOutputPort.findById(cmd.roleId()).isEmpty()) {
            throw new IllegalArgumentException("Role introuvable : " + cmd.roleId());
        }
    }

    @Override
    public UserId creerUtilisateur(CreateUserCmd cmd) {
        if (userOutputPort.existsByLogin(cmd.login())) {
            throw new IllegalArgumentException("Le login existe deja");
        }

        User user = new User(
                new UserId(randomUUID()),
                cmd.login(),
                cmd.passwordHash(),
                true
        );
        userOutputPort.save(user);
        return user.id();
    }

    @Override
    public List<UserDto> listerUtilisateurs() {
        return userOutputPort.findAll().stream()
                .map(u -> new UserDto(u.id(), u.login(), u.actif()))
                .toList();
    }

    @Override
    public void modifierUtilisateur(UUID id, UpdateUserCmd cmd) {
        User user = userOutputPort.findById(new UserId(id))
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable : " + id));
        if (cmd.login() != null) {
            user = user.withLogin(cmd.login());
        }
        if (cmd.actif() != null) {
            user = user.withActif(cmd.actif());
        }
        userOutputPort.save(user);
    }

    @Override
    public void supprimerUtilisateur(UUID id) {
        User user = userOutputPort.findById(new UserId(id))
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable : " + id));
        userOutputPort.delete(user);
    }
}
