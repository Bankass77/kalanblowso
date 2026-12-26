package ml.kalanblowso.identityaccess.application.usecases;

import ml.kalanblowso.identityaccess.application.command.AssignRoleCmd;
import ml.kalanblowso.identityaccess.application.command.CreateUserCmd;
import ml.kalanblowso.identityaccess.application.command.UpdateUserCmd;
import ml.kalanblowso.identityaccess.domain.dto.UserDto;
import ml.kalanblowso.identityaccess.domain.vo.UserId;

import java.util.List;
import java.util.UUID;

/**
 * Cas d'usage utilisateur.
 */
public interface UserUseCase {
    UserId creerUtilisateur(CreateUserCmd cmd);

    void assignerRole(AssignRoleCmd cmd);

    List<UserDto> listerUtilisateurs();

    void modifierUtilisateur(UUID id, UpdateUserCmd cmd);

    void supprimerUtilisateur(UUID id);
}
