package ml.kalanblowso.identityaccess.application.command;

import ml.kalanblowso.identityaccess.domain.vo.RoleId;
import ml.kalanblowso.identityaccess.domain.vo.UserId;

import java.util.UUID;

/**
 * Commande d'affectation d'un role a un utilisateur.
 */
public record AssignRoleCmd(
        UserId userId,
        RoleId roleId,
        String scopeType,
        String scopeId,
        UUID actorId,
        String reason,
        String operation
) {
}
