package ml.kalanblowso.identityaccess.application.port.input;

import ml.kalanblowso.identityaccess.application.command.AssignRoleCmd;
import ml.kalanblowso.identityaccess.application.command.CreateUserCmd;
import ml.kalanblowso.identityaccess.application.port.output.RoleOutputPort;
import ml.kalanblowso.identityaccess.application.port.output.UserOutputPort;
import ml.kalanblowso.identityaccess.application.usecases.UserUseCase;
import ml.kalanblowso.identityaccess.domain.model.UserScope;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    public ml.kalanblowso.identityaccess.domain.vo.UserId creerUtilisateur(CreateUserCmd cmd) {
        if (userOutputPort.existsByLogin(cmd.login())) {
            throw new IllegalArgumentException("Le login existe deja");
        }

        ml.kalanblowso.identityaccess.domain.model.User user = new ml.kalanblowso.identityaccess.domain.model.User(
                new ml.kalanblowso.identityaccess.domain.vo.UserId(java.util.UUID.randomUUID()),
                cmd.login(),
                cmd.passwordHash(),
                true
        );
        userOutputPort.save(user);
        return user.id();
    }
}
