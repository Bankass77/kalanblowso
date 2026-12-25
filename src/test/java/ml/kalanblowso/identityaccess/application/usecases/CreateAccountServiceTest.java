package ml.kalanblowso.identityaccess.application.usecases;

import ml.kalanblowso.identityaccess.application.command.CreateAccountCmd;
import ml.kalanblowso.identityaccess.application.port.input.CreateAccountInputPort;
import ml.kalanblowso.identityaccess.application.port.output.AccountRepository;
import ml.kalanblowso.identityaccess.domain.model.Account;
import ml.kalanblowso.identityaccess.domain.model.AccountStatus;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import ml.kalanblowso.identityaccess.domain.vo.PersonRef;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CreateAccountServiceTest {

    @Test
    void shouldCreateInvitedAccountWithNormalizedLogin() {
        AccountRepository repository = mock(AccountRepository.class);
        when(repository.existsByLogin("parent@example.ml")).thenReturn(false);
        CreateAccountUseCase useCase = new CreateAccountInputPort(repository);
        PersonRef personRef = new PersonRef("LEARNER", UUID.randomUUID());

        AccountId id = useCase.create(new CreateAccountCmd(" Parent@Example.ML ", personRef));

        assertThat(id).isNotNull();
        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().id()).isEqualTo(id);
        assertThat(captor.getValue().login()).isEqualTo("parent@example.ml");
        assertThat(captor.getValue().status()).isEqualTo(AccountStatus.INVITED);
        assertThat(captor.getValue().personRef()).isEqualTo(personRef);
    }

    @Test
    void shouldRejectDuplicateLoginCaseInsensitive() {
        AccountRepository repository = mock(AccountRepository.class);
        when(repository.existsByLogin("parent@example.ml")).thenReturn(true);
        CreateAccountUseCase useCase = new CreateAccountInputPort(repository);

        assertThatThrownBy(() -> useCase.create(new CreateAccountCmd("PARENT@example.ml", null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("login");
        verify(repository, org.mockito.Mockito.never()).save(any());
    }
}
