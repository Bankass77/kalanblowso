package ml.kalanblowso.identityaccess.infrastructure.config.security;

import org.springframework.security.core.AuthenticationException;

/**
 * Le compte exige le TOTP mais n'a pas de facteur actif :
 * le flux doit l'envoyer a l'enrolement, jamais le laisser passer (I4).
 */
public class TotpNotEnrolledException extends AuthenticationException {
    public TotpNotEnrolledException(String message) {
        super(message);
    }
}
