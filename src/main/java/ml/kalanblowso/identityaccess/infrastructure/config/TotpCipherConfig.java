package ml.kalanblowso.identityaccess.infrastructure.config;

import ml.kalanblowso.identityaccess.application.service.TotpSecretCipher;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Cle de chiffrement des secrets TOTP, hors base de donnees :
 * variable d'environnement TOTP_ENCRYPTION_KEY (32 octets en base64).
 */
@Configuration
public class TotpCipherConfig {

    @Bean
    public TotpSecretCipher totpSecretCipher(
            @Value("${app.security.totp.encryption-key:}") String base64Key) {
        return TotpSecretCipher.fromBase64Key(base64Key);
    }
}
