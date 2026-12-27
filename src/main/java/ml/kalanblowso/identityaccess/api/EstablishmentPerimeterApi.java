package ml.kalanblowso.identityaccess.api;

import java.util.Set;
import java.util.UUID;

public interface EstablishmentPerimeterApi {
    /**
     * @throws org.springframework.security.access.AccessDeniedException si aucun établissement connu (accès refusé)
     * @throws ml.kalanblowso.identityaccess.api.EstablishmentPerimeterNotFoundException si établissement hors périmètre (404)
     */
    void assertCanAccess(UUID accountId, String establishmentId);

    Set<String> allowedEstablishmentIds(UUID accountId);
}
