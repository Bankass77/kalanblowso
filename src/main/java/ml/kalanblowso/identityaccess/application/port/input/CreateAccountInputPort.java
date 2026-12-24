package ml.kalanblowso.identityaccess.application.port.input;

import ml.kalanblowso.identityaccess.application.command.CreateAccountCmd;
import ml.kalanblowso.identityaccess.application.port.output.AccountRepository;
import ml.kalanblowso.identityaccess.application.usecases.CreateAccountUseCase;
import ml.kalanblowso.identityaccess.domain.model.Account;
import ml.kalanblowso.identityaccess.domain.model.AccountStatus;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class CreateAccountInputPort implements CreateAccountUseCase {

    private final AccountRepository accountRepository;

    public CreateAccountInputPort(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public AccountId create(CreateAccountCmd cmd) {
        Account account = new Account(
                new AccountId(UUID.randomUUID()),
                cmd.login(),
                AccountStatus.INVITED,
                cmd.personRef());
        if (accountRepository.existsByLogin(account.login())) {
            throw new IllegalArgumentException("Le login existe deja");
        }
        accountRepository.save(account);
        return account.id();
    }
}
