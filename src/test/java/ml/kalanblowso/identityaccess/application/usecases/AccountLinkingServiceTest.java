package ml.kalanblowso.identityaccess.application.usecases;

import ml.kalanblowso.identityaccess.api.AccountLinkingApi;
import ml.kalanblowso.identityaccess.application.port.input.AccountLinkingInputPort;
import ml.kalanblowso.identityaccess.application.port.output.AccountRepository;
import ml.kalanblowso.identityaccess.domain.model.Account;
import ml.kalanblowso.identityaccess.domain.model.AccountStatus;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import ml.kalanblowso.identityaccess.domain.vo.PersonRef;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AccountLinkingServiceTest {

    @Test
    void shouldRelinkAccountsToSurvivingPersonRef() {
        AccountRepository repository = mock(AccountRepository.class);
        AccountLinkingApi api = new AccountLinkingInputPort(repository);
        PersonRef oldRef = new PersonRef("LEARNER", UUID.randomUUID());
        PersonRef newRef = new PersonRef("LEARNER", UUID.randomUUID());
        Account account = new Account(new AccountId(UUID.randomUUID()), "a@b.ml", AccountStatus.ACTIVE, oldRef);
        when(repository.findByPersonRef(oldRef)).thenReturn(List.of(account));

        api.relink(oldRef, newRef);

        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().id()).isEqualTo(account.id());
        assertThat(captor.getValue().personRef()).isEqualTo(newRef);
        assertThat(captor.getValue().login()).isEqualTo(account.login());
    }

    @Test
    void shouldBeIdempotentWhenNoAccountReferencesOldRef() {
        AccountRepository repository = mock(AccountRepository.class);
        AccountLinkingApi api = new AccountLinkingInputPort(repository);
        PersonRef oldRef = new PersonRef("LEARNER", UUID.randomUUID());
        PersonRef newRef = new PersonRef("LEARNER", UUID.randomUUID());
        when(repository.findByPersonRef(oldRef)).thenReturn(List.of());

        api.relink(oldRef, newRef);
        api.relink(oldRef, newRef);

        verify(repository, never()).save(org.mockito.ArgumentMatchers.any());
    }
}
