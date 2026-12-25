package ml.kalanblowso.identityaccess.application.port.output;

import ml.kalanblowso.identityaccess.domain.model.RoleAssignment;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;

import java.util.List;

public interface RoleAssignmentRepository {
    void save(RoleAssignment roleAssignment);
    List<RoleAssignment> findByAccountId(AccountId accountId);
    /** Retire toutes les attributions du compte (revocation D-S1, effet au prochain token). */
    void deleteByAccountId(AccountId accountId);
}
