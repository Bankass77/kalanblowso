package ml.kalanblowso.identityaccess.application.usecases;

import ml.kalanblowso.identityaccess.application.command.CreateAccountWithoutEmailCmd;
import ml.kalanblowso.identityaccess.application.port.input.CreateAccountInputPort;
import ml.kalanblowso.identityaccess.application.port.output.AccountRepository;
import ml.kalanblowso.identityaccess.domain.model.Account;
import ml.kalanblowso.identityaccess.domain.model.AccountStatus;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import ml.kalanblowso.identityaccess.domain.vo.PersonRef;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CreateAccountWithoutEmailTest {

    @Test
    void shouldGenerateUniqueUsernameWhenEmailAbsent() {
        AccountRepository repository = mock(AccountRepository.class);
        when(repository.existsByLogin("aminata.diallo")).thenReturn(true);
        when(repository.existsByLogin("aminata.diallo2")).thenReturn(false);
        CreateAccountUseCase useCase = new CreateAccountInputPort(repository);
        PersonRef personRef = new PersonRef("GUARDIAN", UUID.randomUUID());

        AccountId id = useCase.createWithoutEmail(
                new CreateAccountWithoutEmailCmd("Aminata", "Diallo", personRef));

        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().id()).isEqualTo(id);
        assertThat(captor.getValue().login()).isEqualTo("aminata.diallo2");
        assertThat(captor.getValue().status()).isEqualTo(AccountStatus.INVITED);
        assertThat(captor.getValue().personRef()).isEqualTo(personRef);
    }

    @Test
    void shouldStripAccentsFromGeneratedUsername() {
        AccountRepository repository = mock(AccountRepository.class);
        when(repository.existsByLogin(org.mockito.ArgumentMatchers.anyString())).thenReturn(false);
        CreateAccountUseCase useCase = new CreateAccountInputPort(repository);

        useCase.createWithoutEmail(new CreateAccountWithoutEmailCmd("Élise", "N'Diaye", null));

        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().login()).matches("[a-z0-9.]+");
    }
}
