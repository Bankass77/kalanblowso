package ml.kalanblowso.identityaccess.application.port.input;

import ml.kalanblowso.identityaccess.api.ChildView;
import ml.kalanblowso.identityaccess.api.CurrentUserView;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CurrentUserQueryInputPortTest {

    @Mock AccountRepository accountRepository;
    @Mock RoleAssignmentRepository roleAssignmentRepository;
    @Mock StudentRegistryFacade studentRegistryFacade;
    @InjectMocks CurrentUserQueryInputPort service;

    @Test
    void resolvesCurrentUserWithRoleAndChildren() {
        UUID accountId = UUID.randomUUID();
        UUID personId = UUID.randomUUID();
        UUID learnerId = UUID.randomUUID();
        Account account = new Account(new AccountId(accountId), "parent@example.com", AccountStatus.ACTIVE, new PersonRef("GUARDIAN", personId));
        when(accountRepository.findById(new AccountId(accountId))).thenReturn(Optional.of(account));
        when(roleAssignmentRepository.findByAccountId(new AccountId(accountId)))
                .thenReturn(List.of(new RoleAssignment(new AccountId(accountId), "PARENT", "PLATFORM", "GLOBAL", LocalDate.now().minusDays(1), null)));
        when(studentRegistryFacade.findLearnersForGuardian("GUARDIAN", personId))
                .thenReturn(List.of(new LearnerView(learnerId, "MAT-1", true)));

        CurrentUserView view = service.getCurrentUser(accountId.toString()).orElseThrow();

        assertThat(view.accountId()).isEqualTo(accountId);
        assertThat(view.login()).isEqualTo("parent@example.com");
        assertThat(view.role()).isEqualTo("PARENT");
        assertThat(view.children()).containsExactly(new ChildView(learnerId, "MAT-1", true));
    }

    @Test
    void returnsEmptyWhenAccountMissing() {
        UUID accountId = UUID.randomUUID();
        when(accountRepository.findById(new AccountId(accountId))).thenReturn(Optional.empty());
        assertThat(service.getCurrentUser(accountId.toString())).isEmpty();
    }
}
