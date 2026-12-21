package ml.kalanblowso.identityaccess.api;

import ml.kalanblowso.identityaccess.application.command.CreateUserCmd;
import ml.kalanblowso.identityaccess.domain.vo.UserId;

/**
 * Facade publique du module identityaccess.
 */
public interface UserFacade {
    UserId creerUtilisateur(CreateUserCmd cmd);
}
