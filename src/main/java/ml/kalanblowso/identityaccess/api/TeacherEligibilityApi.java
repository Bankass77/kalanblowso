package ml.kalanblowso.identityaccess.api;

import java.util.UUID;

public interface TeacherEligibilityApi {
    boolean isActiveTeacherInEstablishment(UUID accountId, UUID establishmentId);
}
