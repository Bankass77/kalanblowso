package ml.kalanblowso.identityaccess.application.port.input;

import ml.kalanblowso.academicstructure.api.AcademicStructureFacade;
import ml.kalanblowso.academicstructure.domain.vo.SchoolClassId;
import ml.kalanblowso.enrollment.api.EnrollmentFacade;
import ml.kalanblowso.identityaccess.api.EstablishmentPerimeterApi;
import ml.kalanblowso.identityaccess.api.EstablishmentPerimeterNotFoundException;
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
    private final EstablishmentPerimeterApi establishmentPerimeterApi;
    private final EnrollmentFacade enrollmentFacade;
    private final AcademicStructureFacade academicStructureFacade;

    public AccountAccessGuardInputPort(AccountRepository accountRepository,
                                       RoleAssignmentRepository roleAssignmentRepository,
                                       StudentRegistryFacade studentRegistryFacade,
                                       EstablishmentPerimeterApi establishmentPerimeterApi,
                                       EnrollmentFacade enrollmentFacade,
                                       AcademicStructureFacade academicStructureFacade) {
        this.accountRepository = accountRepository;
        this.roleAssignmentRepository = roleAssignmentRepository;
        this.studentRegistryFacade = studentRegistryFacade;
        this.establishmentPerimeterApi = establishmentPerimeterApi;
        this.enrollmentFacade = enrollmentFacade;
        this.academicStructureFacade = academicStructureFacade;
    }

    @Override
    public void assertCanReadLearner(String subject, UUID learnerId) {
        Account account = resolveAccount(subject);
        String role = resolveRole(account.id());
        if ("ADMIN".equalsIgnoreCase(role) || "VIE_SCOLAIRE".equalsIgnoreCase(role)) {
            assertLearnerInAccountPerimeter(account.id(), learnerId);
            return;
        }
        if ("ELEVE".equalsIgnoreCase(role) || "STUDENT".equalsIgnoreCase(role)) {
            if (isSelfLearner(account, learnerId)) {
                return;
            }
            throw new SecurityException("Acces refuse au learner " + learnerId);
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
        if (!isSelfLearner(account, learnerId)) {
            throw new SecurityException("Acces refuse au learner " + learnerId);
        }
    }

    private boolean isSelfLearner(Account account, UUID learnerId) {
        if (account.personRef() == null || account.personRef().id() == null) {
            return false;
        }
        return studentRegistryFacade.findLearnerByPersonRef(account.personRef().type(), account.personRef().id())
                .map(v -> learnerId.equals(v.id()))
                .orElse(false);
    }

    private boolean isLinkedLearner(Account account, UUID learnerId) {
        if (account.personRef() == null || account.personRef().id() == null || account.personRef().type() == null) {
            return false;
        }
        List<LearnerView> learners = studentRegistryFacade.findLearnersForGuardian(account.personRef().type(), account.personRef().id());
        return learners.stream().anyMatch(l -> learnerId.equals(l.id()));
    }

    private void assertLearnerInAccountPerimeter(AccountId accountId, UUID learnerId) {
        // 404 si hors périmètre établissement (règle demandée)
        UUID classId = enrollmentFacade.findCurrentClassIdForLearner(learnerId)
                .orElseThrow(() -> new EstablishmentPerimeterNotFoundException("Learner hors périmètre"));
        var schoolClass = academicStructureFacade.findSchoolClass(new SchoolClassId(classId))
                .orElseThrow(() -> new EstablishmentPerimeterNotFoundException("Classe introuvable"));
        establishmentPerimeterApi.assertCanAccess(accountId.getId(), String.valueOf(schoolClass.etablissementId()));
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
