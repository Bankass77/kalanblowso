package ml.kalanblowso.identityaccess.application.port.input;

import ml.kalanblowso.identityaccess.api.AccountLinkingApi;
import ml.kalanblowso.identityaccess.application.port.output.AccountRepository;
import ml.kalanblowso.identityaccess.domain.vo.PersonRef;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AccountLinkingInputPort implements AccountLinkingApi {

    private final AccountRepository accountRepository;

    public AccountLinkingInputPort(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public void relink(PersonRef oldRef, PersonRef newRef) {
        accountRepository.findByPersonRef(oldRef).forEach(account ->
                accountRepository.save(account.withPersonRef(newRef)));
    }
}
