package ml.kalanblowso.identityaccess.application.port.input;

import ml.kalanblowso.academicstructure.api.AcademicStructureFacade;
import ml.kalanblowso.academicstructure.api.SchoolClassView;
import ml.kalanblowso.academicstructure.domain.vo.SchoolClassId;
import ml.kalanblowso.enrollment.api.EnrollmentFacade;
import ml.kalanblowso.identityaccess.api.EstablishmentPerimeterApi;
import ml.kalanblowso.identityaccess.api.EstablishmentPerimeterNotFoundException;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountAccessGuardInputPortTest {

    @Mock AccountRepository accountRepository;
    @Mock RoleAssignmentRepository roleAssignmentRepository;
    @Mock StudentRegistryFacade studentRegistryFacade;
    @Mock EstablishmentPerimeterApi establishmentPerimeterApi;
    @Mock EnrollmentFacade enrollmentFacade;
    @Mock AcademicStructureFacade academicStructureFacade;
    @InjectMocks AccountAccessGuardInputPort guard;

    @Test
    void readAllowedForLinkedChild() {
        UUID accountId = UUID.randomUUID();
        UUID personId = UUID.randomUUID();
        UUID learnerId = UUID.randomUUID();
        when(accountRepository.findById(new AccountId(accountId))).thenReturn(Optional.of(
                new Account(new AccountId(accountId), "p@ex.ml", AccountStatus.ACTIVE, new PersonRef("GUARDIAN", personId))));
        when(roleAssignmentRepository.findByAccountId(new AccountId(accountId))).thenReturn(List.of());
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
        when(roleAssignmentRepository.findByAccountId(new AccountId(accountId))).thenReturn(List.of());
        when(studentRegistryFacade.findLearnersForGuardian("GUARDIAN", personId)).thenReturn(List.of());

        assertThatThrownBy(() -> guard.assertCanReadLearner(accountId.toString(), learnerId))
                .isInstanceOf(SecurityException.class);
    }

    @Test
    void eleveSelfAllowed() {
        UUID accountId = UUID.randomUUID();
        UUID personId = UUID.randomUUID();
        UUID learnerId = UUID.randomUUID();
        when(accountRepository.findById(new AccountId(accountId))).thenReturn(Optional.of(
                new Account(new AccountId(accountId), "e@ex.ml", AccountStatus.ACTIVE, new PersonRef("LEARNER", personId))));
        when(roleAssignmentRepository.findByAccountId(new AccountId(accountId)))
                .thenReturn(List.of(new RoleAssignment(new AccountId(accountId), "ELEVE", "ETABLISSEMENT", "ETAB", LocalDate.now().minusDays(1), null)));
        when(studentRegistryFacade.findLearnerByPersonRef("LEARNER", personId))
                .thenReturn(Optional.of(new LearnerView(learnerId, "MAT-1", true)));

        assertThatCode(() -> guard.assertCanReadLearner(accountId.toString(), learnerId)).doesNotThrowAnyException();
    }

    @Test
    void eleveOtherLearnerDenied() {
        UUID accountId = UUID.randomUUID();
        UUID personId = UUID.randomUUID();
        UUID learnerId = UUID.randomUUID();
        UUID otherLearner = UUID.randomUUID();
        when(accountRepository.findById(new AccountId(accountId))).thenReturn(Optional.of(
                new Account(new AccountId(accountId), "e@ex.ml", AccountStatus.ACTIVE, new PersonRef("LEARNER", personId))));
        when(roleAssignmentRepository.findByAccountId(new AccountId(accountId)))
                .thenReturn(List.of(new RoleAssignment(new AccountId(accountId), "ELEVE", "ETABLISSEMENT", "ETAB", LocalDate.now().minusDays(1), null)));
        when(studentRegistryFacade.findLearnerByPersonRef("LEARNER", personId))
                .thenReturn(Optional.of(new LearnerView(learnerId, "MAT-1", true)));

        assertThatThrownBy(() -> guard.assertCanReadLearner(accountId.toString(), otherLearner))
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
        when(studentRegistryFacade.findLearnerByPersonRef("LEARNER", personId))
                .thenReturn(Optional.of(new LearnerView(learnerId, "MAT-1", true)));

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
    void adminAllowedForLearnerInOwnEstablishment() {
        UUID accountId = UUID.randomUUID();
        UUID learnerId = UUID.randomUUID();
        UUID classId = UUID.randomUUID();
        UUID etabId = UUID.randomUUID();
        when(accountRepository.findById(new AccountId(accountId))).thenReturn(Optional.of(
                new Account(new AccountId(accountId), "admin@ex.ml", AccountStatus.ACTIVE, new PersonRef("STAFF", UUID.randomUUID()))));
        when(roleAssignmentRepository.findByAccountId(new AccountId(accountId)))
                .thenReturn(List.of(new RoleAssignment(new AccountId(accountId), "ADMIN", "ETABLISSEMENT", etabId.toString(), LocalDate.now().minusDays(1), null)));
        when(enrollmentFacade.findCurrentClassIdForLearner(learnerId)).thenReturn(Optional.of(classId));
        when(academicStructureFacade.findSchoolClass(new SchoolClassId(classId))).thenReturn(Optional.of(
                new SchoolClassView(new SchoolClassId(classId), etabId, "6A", 6, true, UUID.randomUUID())));
        doNothing().when(establishmentPerimeterApi).assertCanAccess(accountId, etabId.toString());

        assertThatCode(() -> guard.assertCanReadLearner(accountId.toString(), learnerId)).doesNotThrowAnyException();
    }

    @Test
    void adminDeniedForLearnerInOtherEstablishment() {
        UUID accountId = UUID.randomUUID();
        UUID learnerId = UUID.randomUUID();
        UUID classId = UUID.randomUUID();
        UUID etabId = UUID.randomUUID();
        when(accountRepository.findById(new AccountId(accountId))).thenReturn(Optional.of(
                new Account(new AccountId(accountId), "admin@ex.ml", AccountStatus.ACTIVE, new PersonRef("STAFF", UUID.randomUUID()))));
        when(roleAssignmentRepository.findByAccountId(new AccountId(accountId)))
                .thenReturn(List.of(new RoleAssignment(new AccountId(accountId), "ADMIN", "ETABLISSEMENT", UUID.randomUUID().toString(), LocalDate.now().minusDays(1), null)));
        when(enrollmentFacade.findCurrentClassIdForLearner(learnerId)).thenReturn(Optional.of(classId));
        when(academicStructureFacade.findSchoolClass(new SchoolClassId(classId))).thenReturn(Optional.of(
                new SchoolClassView(new SchoolClassId(classId), etabId, "6A", 6, true, UUID.randomUUID())));
        doThrow(new EstablishmentPerimeterNotFoundException("hors périmètre")).when(establishmentPerimeterApi).assertCanAccess(accountId, etabId.toString());

        assertThatThrownBy(() -> guard.assertCanReadLearner(accountId.toString(), learnerId))
                .isInstanceOf(EstablishmentPerimeterNotFoundException.class);
    }
}
