package ml.kalanblowso.identityaccess.application.port.input;

import ml.kalanblowso.identityaccess.application.port.output.AccountRepository;
import ml.kalanblowso.identityaccess.application.port.output.RoleAssignmentRepository;
import ml.kalanblowso.identityaccess.domain.model.Account;
import ml.kalanblowso.identityaccess.domain.model.RoleAssignment;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import ml.kalanblowso.studentregistry.api.LearnerView;
import ml.kalanblowso.studentregistry.api.StudentRegistryFacade;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class AccountAccessGuardInputPort implements AccountAccessGuard {

    private final AccountRepository accountRepository;
    private final RoleAssignmentRepository roleAssignmentRepository;
    private final StudentRegistryFacade studentRegistryFacade;

    public AccountAccessGuardInputPort(AccountRepository accountRepository,
                                       RoleAssignmentRepository roleAssignmentRepository,
                                       StudentRegistryFacade studentRegistryFacade) {
        this.accountRepository = accountRepository;
        this.roleAssignmentRepository = roleAssignmentRepository;
        this.studentRegistryFacade = studentRegistryFacade;
    }

    @Override
    public void assertCanReadLearner(String subject, UUID learnerId) {
        Account account = resolveAccount(subject);
        String role = resolveRole(account.id());
        if ("ADMIN".equalsIgnoreCase(role) || "VIE_SCOLAIRE".equalsIgnoreCase(role)) {
            return;
        }
        if (!isLinkedLearner(account, learnerId)) {
            throw new SecurityException("Acces refuse au learner " + learnerId);
        }
    }

    @Override
    public void assertCanWriteLearnerAsStudent(String subject, UUID learnerId) {
        Account account = resolveAccount(subject);
        String role = resolveRole(account.id());
        if (!"ELEVE".equalsIgnoreCase(role) && !"STUDENT".equalsIgnoreCase(role)) {
            throw new SecurityException("Ecriture reservee a l'eleve");
        }
        if (!isLinkedLearner(account, learnerId)) {
            throw new SecurityException("Acces refuse au learner " + learnerId);
        }
    }

    private boolean isLinkedLearner(String subject, UUID learnerId) {
        Account account = resolveAccount(subject);
        return isLinkedLearner(account, learnerId);
    }

    private boolean isLinkedLearner(Account account, UUID learnerId) {
        if (account.personRef() == null || account.personRef().id() == null || account.personRef().type() == null) {
            return false;
        }
        List<LearnerView> learners = studentRegistryFacade.findLearnersForGuardian(account.personRef().type(), account.personRef().id());
        return learners.stream().anyMatch(l -> learnerId.equals(l.id()));
    }

    private Account resolveAccount(String subject) {
        UUID accountUuid;
        try {
            accountUuid = UUID.fromString(subject);
        } catch (Exception e) {
            throw new SecurityException("Sujet invalide");
        }
        return accountRepository.findById(new AccountId(accountUuid))
                .orElseThrow(() -> new SecurityException("Compte introuvable"));
    }

    private String resolveRole(AccountId accountId) {
        return roleAssignmentRepository.findByAccountId(accountId).stream()
                .map(RoleAssignment::role)
                .findFirst()
                .orElse("NONE");
    }
}
