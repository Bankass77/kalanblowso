package ml.kalanblowso.identityaccess.api;

import ml.kalanblowso.identityaccess.domain.vo.PersonRef;

/**
 * Liaison de comptes lors d'une fusion de dossiers personnes dans
 * studentregistry : les comptes pointant sur l'ancien PersonRef sont
 * repointes sur le PersonRef survivant. Idempotent.
 */
public interface AccountLinkingApi {
    void relink(PersonRef oldRef, PersonRef newRef);
}
