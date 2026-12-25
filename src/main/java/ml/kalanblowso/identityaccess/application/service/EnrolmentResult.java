package ml.kalanblowso.identityaccess.application.service;

import java.util.List;

/**
 * Resultat d'enrolement TOTP : secret et codes de secours en clair,
 * retournes UNE seule fois a l'enrolement (jamais persistés en clair).
 */
public record EnrolmentResult(
        String secretBase32,
        String otpauthUri,
        List<String> recoveryCodes
) {
    public EnrolmentResult {
        recoveryCodes = List.copyOf(recoveryCodes);
    }
}
