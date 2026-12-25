package ml.kalanblowso.identityaccess.application.port.output;

import com.nimbusds.jose.jwk.RSAKey;

import java.util.List;

public interface SigningKeyRing {

    /**
     * Retourne la clé privée utilisée pour signer
     * les nouveaux JWT.
     */
    RSAKey activeSigningKey();

    /**
     * Retourne les clés publiées dans le JWKS :
     * - clé active avec sa clé privée en mémoire ;
     * - anciennes clés publiques uniquement.
     */
    List<RSAKey> publishedKeys();
}
