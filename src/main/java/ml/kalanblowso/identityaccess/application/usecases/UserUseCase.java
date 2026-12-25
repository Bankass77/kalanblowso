package ml.kalanblowso.identityaccess.application.usecases;

import ml.kalanblowso.identityaccess.application.command.AssignRoleCmd;
import ml.kalanblowso.identityaccess.application.command.CreateUserCmd;
import ml.kalanblowso.identityaccess.domain.vo.UserId;

/**
 * Cas d'usage utilisateur.
 */
public interface UserUseCase {
    UserId creerUtilisateur(CreateUserCmd cmd);

    void assignerRole(AssignRoleCmd cmd);
}
