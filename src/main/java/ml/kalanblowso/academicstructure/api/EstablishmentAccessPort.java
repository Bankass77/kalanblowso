package ml.kalanblowso.academicstructure.api;

import java.util.UUID;

public interface EstablishmentAccessPort {
    void assertCanAccess(UUID accountId, String establishmentId);
}
