package ml.kalanblowso.identityaccess.infrastructure.config;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.RSAKey;
import ml.kalanblowso.identityaccess.application.port.output.SigningKeyRing;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateCrtKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/**
 * Cles de signature JWT persistantes, hors base (configurees par
 * l'environnement, jamais versionnees) :
 * - cle active : PKCS8 RSA prive (base64) definie par
 *   {@code app.security.signing.private-key-pkcs8}, kid explicite pour la rotation ;
 * - rotation : publier l'ancienne cle publique (base64 X.509, virgules) dans
 *   {@code app.security.signing.previous-public-keys}, attendre l'expiration
 *   des access tokens emis (&le; 15 min, IA-10), puis retirer l'ancienne cle ;
 * - propriete absente (tests/dev uniquement) : paire ephemere generee au
 *   demarrage, les tokens emis sont invalides au redemarrage.
 */
@Component
public class ConfigSigningKeyRing implements SigningKeyRing {

    private static final Logger log = LoggerFactory.getLogger(ConfigSigningKeyRing.class);

    private final RSAKey activeKey;
    private final List<RSAKey> publishedKeys;

    public ConfigSigningKeyRing(
            @Value("${app.security.signing.private-key-pkcs8:}") String privateKeyPkcs8,
            @Value("${app.security.signing.key-id:kalanblowso-1}") String keyId,
            @Value("${app.security.signing.previous-public-keys:}") String previousPublicKeys) {
        this.activeKey = parseActiveKey(privateKeyPkcs8, keyId);
        this.publishedKeys = new ArrayList<>();
        this.publishedKeys.add(activeKey);
        this.publishedKeys.addAll(parsePreviousKeys(previousPublicKeys));
    }

    @Override
    public RSAKey activeSigningKey() {
        return activeKey;
    }

    @Override
    public List<RSAKey> publishedKeys() {
        return List.copyOf(publishedKeys);
    }

    private RSAKey parseActiveKey(String base64Pkcs8, String keyId) {
        try {
            if (base64Pkcs8 == null || base64Pkcs8.isBlank()) {
                log.warn("Cle de signature absente (SIGNING_KEY_PKCS8) : paire ephemere de test/dev, "
                        + "les tokens seront invalides au redemarrage");
                KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
                generator.initialize(2048);
                KeyPair keyPair = generator.generateKeyPair();
                return new RSAKey.Builder((RSAPublicKey) keyPair.getPublic())
                        .privateKey((java.security.interfaces.RSAPrivateKey) keyPair.getPrivate())
                        .keyID(keyId)
                        .algorithm(JWSAlgorithm.RS256)
                        .build();
            }
            byte[] der = Base64.getDecoder().decode(base64Pkcs8.trim());
            RSAPrivateCrtKey privateKey = (RSAPrivateCrtKey) KeyFactory.getInstance("RSA")
                    .generatePrivate(new PKCS8EncodedKeySpec(der));
            RSAPublicKey publicKey = (RSAPublicKey) KeyFactory.getInstance("RSA")
                    .generatePublic(new java.security.spec.RSAPublicKeySpec(
                            privateKey.getModulus(), privateKey.getPublicExponent()));
            return new RSAKey.Builder(publicKey)
                    .privateKey(privateKey)
                    .keyID(keyId)
                    .algorithm(JWSAlgorithm.RS256)
                    .build();
        } catch (Exception e) {
            throw new IllegalStateException("Cle de signature PKCS8 illisible", e);
        }
    }

    private List<RSAKey> parsePreviousKeys(String previousPublicKeys) {
        List<RSAKey> previous = new ArrayList<>();
        if (previousPublicKeys == null || previousPublicKeys.isBlank()) {
            return previous;
        }
        try {
            String[] entries = previousPublicKeys.split(",");
            for (int i = 0; i < entries.length; i++) {
                String entry = entries[i].trim();
                if (entry.isBlank()) {
                    continue;
                }
                byte[] der = Base64.getDecoder().decode(entry);
                RSAPublicKey publicKey = (RSAPublicKey) KeyFactory.getInstance("RSA")
                        .generatePublic(new X509EncodedKeySpec(der));
                previous.add(new RSAKey.Builder(publicKey)
                        .keyID("previous-" + (i + 1))
                        .algorithm(JWSAlgorithm.RS256)
                        .build());
            }
            return previous;
        } catch (Exception e) {
            throw new IllegalStateException("Cle publique precedente illisible", e);
        }
    }
}
