package ml.kalanblowso.identityaccess.application.port.input;

import ml.kalanblowso.identityaccess.application.command.CreateAccountCmd;
import ml.kalanblowso.identityaccess.application.command.CreateAccountWithoutEmailCmd;
import ml.kalanblowso.identityaccess.application.port.output.AccountRepository;
import ml.kalanblowso.identityaccess.application.usecases.CreateAccountUseCase;
import ml.kalanblowso.identityaccess.domain.model.Account;
import ml.kalanblowso.identityaccess.domain.model.AccountStatus;
import ml.kalanblowso.identityaccess.domain.model.ModelValidation;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.Locale;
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

    @Override
    public AccountId createWithoutEmail(CreateAccountWithoutEmailCmd cmd) {
        String base = slug(cmd.firstName()) + "." + slug(cmd.lastName());
        String candidate = base;
        int suffix = 2;
        while (accountRepository.existsByLogin(candidate)) {
            candidate = base + suffix++;
        }
        Account account = new Account(
                new AccountId(UUID.randomUUID()),
                candidate,
                AccountStatus.INVITED,
                cmd.personRef());
        accountRepository.save(account);
        return account.id();
    }

    private String slug(String value) {
        String required = ModelValidation.requiredText(value, "Le nom");
        String withoutAccents = Normalizer.normalize(required, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        String slugged = withoutAccents.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", ".")
                .replaceAll("^\\.+|\\.+$", "")
                .replaceAll("\\.{2,}", ".");
        if (slugged.isBlank()) {
            throw new IllegalArgumentException("Le nom ne permet pas de generer un login");
        }
        return slugged;
    }
}
