package ml.kalanblowso.identityaccess.application.port.input;

import ml.kalanblowso.identityaccess.application.port.output.AccountRepository;
import ml.kalanblowso.identityaccess.application.port.output.RoleAssignmentRepository;
import ml.kalanblowso.identityaccess.domain.model.Account;
import ml.kalanblowso.identityaccess.domain.model.AccountStatus;
import ml.kalanblowso.identityaccess.domain.model.RoleAssignment;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import ml.kalanblowso.identityaccess.domain.vo.PersonRef;
import ml.kalanblowso.studentregistry.api.LearnerView;
import ml.kalanblowso.studentregistry.api.StudentRegistryFacade;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountAccessGuardInputPortTest {

    @Mock AccountRepository accountRepository;
    @Mock RoleAssignmentRepository roleAssignmentRepository;
    @Mock StudentRegistryFacade studentRegistryFacade;
    @InjectMocks AccountAccessGuardInputPort guard;

    @Test
    void readAllowedForLinkedChild() {
        UUID accountId = UUID.randomUUID();
        UUID personId = UUID.randomUUID();
        UUID learnerId = UUID.randomUUID();
        when(accountRepository.findById(new AccountId(accountId))).thenReturn(Optional.of(
                new Account(new AccountId(accountId), "p@ex.ml", AccountStatus.ACTIVE, new PersonRef("GUARDIAN", personId))));
        when(studentRegistryFacade.findLearnersForGuardian("GUARDIAN", personId))
                .thenReturn(List.of(new LearnerView(learnerId, "MAT-1", true)));

        assertThatCode(() -> guard.assertCanReadLearner(accountId.toString(), learnerId)).doesNotThrowAnyException();
    }

    @Test
    void readDeniedWhenNotLinked() {
        UUID accountId = UUID.randomUUID();
        UUID personId = UUID.randomUUID();
        UUID learnerId = UUID.randomUUID();
        when(accountRepository.findById(new AccountId(accountId))).thenReturn(Optional.of(
                new Account(new AccountId(accountId), "p@ex.ml", AccountStatus.ACTIVE, new PersonRef("GUARDIAN", personId))));
        when(studentRegistryFacade.findLearnersForGuardian("GUARDIAN", personId)).thenReturn(List.of());

        assertThatThrownBy(() -> guard.assertCanReadLearner(accountId.toString(), learnerId))
                .isInstanceOf(SecurityException.class);
    }

    @Test
    void writeAllowedOnlyForStudentSelf() {
        UUID accountId = UUID.randomUUID();
        UUID personId = UUID.randomUUID();
        UUID learnerId = UUID.randomUUID();
        when(accountRepository.findById(new AccountId(accountId))).thenReturn(Optional.of(
                new Account(new AccountId(accountId), "e@ex.ml", AccountStatus.ACTIVE, new PersonRef("LEARNER", personId))));
        when(roleAssignmentRepository.findByAccountId(new AccountId(accountId)))
                .thenReturn(List.of(new RoleAssignment(new AccountId(accountId), "ELEVE", "PLATFORM", "GLOBAL", LocalDate.now().minusDays(1), null)));
        when(studentRegistryFacade.findLearnersForGuardian("LEARNER", personId))
                .thenReturn(List.of(new LearnerView(learnerId, "MAT-1", true)));

        assertThatCode(() -> guard.assertCanWriteLearnerAsStudent(accountId.toString(), learnerId)).doesNotThrowAnyException();
    }

    @Test
    void writeDeniedForParent() {
        UUID accountId = UUID.randomUUID();
        UUID personId = UUID.randomUUID();
        UUID learnerId = UUID.randomUUID();
        when(accountRepository.findById(new AccountId(accountId))).thenReturn(Optional.of(
                new Account(new AccountId(accountId), "p@ex.ml", AccountStatus.ACTIVE, new PersonRef("GUARDIAN", personId))));
        when(roleAssignmentRepository.findByAccountId(new AccountId(accountId)))
                .thenReturn(List.of(new RoleAssignment(new AccountId(accountId), "PARENT", "PLATFORM", "GLOBAL", LocalDate.now().minusDays(1), null)));

        assertThatThrownBy(() -> guard.assertCanWriteLearnerAsStudent(accountId.toString(), learnerId))
                .isInstanceOf(SecurityException.class);
    }

    @Test
    void readAllowedForAdminEvenWithoutLink() {
        UUID accountId = UUID.randomUUID();
        UUID learnerId = UUID.randomUUID();
        when(accountRepository.findById(new AccountId(accountId))).thenReturn(Optional.of(
                new Account(new AccountId(accountId), "admin@ex.ml", AccountStatus.ACTIVE, new PersonRef("STAFF", UUID.randomUUID()))));
        when(roleAssignmentRepository.findByAccountId(new AccountId(accountId)))
                .thenReturn(List.of(new RoleAssignment(new AccountId(accountId), "ADMIN", "PLATFORM", "GLOBAL", LocalDate.now().minusDays(1), null)));

        assertThatCode(() -> guard.assertCanReadLearner(accountId.toString(), learnerId)).doesNotThrowAnyException();
    }
}
