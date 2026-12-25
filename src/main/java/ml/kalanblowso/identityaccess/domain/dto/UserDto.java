package ml.kalanblowso.identityaccess.domain.dto;

import ml.kalanblowso.identityaccess.domain.vo.UserId;

/**
 * DTO de transfert pour un utilisateur.
 */
public record UserDto(
        UserId id,
        String login,
        boolean actif
) {
}
