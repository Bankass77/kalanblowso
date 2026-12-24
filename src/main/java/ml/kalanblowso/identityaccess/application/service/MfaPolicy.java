package ml.kalanblowso.identityaccess.application.service;

import ml.kalanblowso.identityaccess.application.port.output.RoleAssignmentRepository;
import ml.kalanblowso.identityaccess.application.port.output.TotpCredentialRepository;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Set;

/**
 * Politique d'obligation TOTP (IA-06/IA-07) :
 * - obligatoire pour les roles du personnel (administrateurs, directeurs, enseignants)
 *   des qu'une attribution est active ;
 * - obligatoire aussi des qu'un facteur TOTP actif existe (enrolement volontaire) ;
 * - jamais exigee sinon (parents/eleves non enroles : IA-07).
 */
@Service
public class MfaPolicy {

    static final Set<String> STAFF_ROLES = Set.of("ADMINISTRATEUR", "DIRECTEUR", "ENSEIGNANT");
    static final String FACTOR_TOTP = "FACTOR_TOTP";

    private final RoleAssignmentRepository roleAssignmentRepository;
    private final TotpCredentialRepository totpCredentialRepository;
    private final Clock clock;

    public MfaPolicy(RoleAssignmentRepository roleAssignmentRepository,
                     TotpCredentialRepository totpCredentialRepository,
                     Clock clock) {
        this.roleAssignmentRepository = roleAssignmentRepository;
        this.totpCredentialRepository = totpCredentialRepository;
        this.clock = clock;
    }

    public boolean isTotpRequired(AccountId accountId) {
        boolean enrolled = totpCredentialRepository.findByAccountId(accountId)
                .map(c -> c.active())
                .orElse(false);
        if (enrolled) {
            return true;
        }
        LocalDate today = LocalDate.now(clock);
        return roleAssignmentRepository.findByAccountId(accountId).stream()
                .filter(a -> STAFF_ROLES.contains(a.role()))
                .anyMatch(a -> a.covers(a.scopeType(), a.scopeId(), today));
    }

    public boolean isSatisfied(Authentication authentication, AccountId accountId) {
        if (!isTotpRequired(accountId)) {
            return true;
        }
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> FACTOR_TOTP.equals(authority.getAuthority()));
    }
}
