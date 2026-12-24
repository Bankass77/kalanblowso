package ml.kalanblowso.identityaccess.infrastructure.adapter.out;

import ml.kalanblowso.identityaccess.application.port.output.AccountRepository;
import ml.kalanblowso.identityaccess.domain.model.Account;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import ml.kalanblowso.identityaccess.domain.vo.PersonRef;
import ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.entity.AccountJpaEntity;
import ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.repository.AccountJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class AccountRepositoryAdapter implements AccountRepository {

    private final AccountJpaRepository accountJpaRepository;

    public AccountRepositoryAdapter(AccountJpaRepository accountJpaRepository) {
        this.accountJpaRepository = accountJpaRepository;
    }

    @Override
    public Optional<Account> findById(AccountId id) {
        return accountJpaRepository.findById(id.getId()).map(AccountJpaEntity::toDomaine);
    }

    @Override
    public Optional<Account> findByLogin(String login) {
        return accountJpaRepository.findByLogin(login).map(AccountJpaEntity::toDomaine);
    }

    @Override
    public boolean existsByLogin(String login) {
        return accountJpaRepository.existsByLogin(login);
    }

    @Override
    public List<Account> findByPersonRef(PersonRef personRef) {
        return accountJpaRepository.findByPersonRefTypeAndPersonRefId(personRef.type(), personRef.id()).stream()
                .map(AccountJpaEntity::toDomaine)
                .toList();
    }

    @Override
    public void save(Account account) {
        accountJpaRepository.save(new AccountJpaEntity(
                account.id().getId(),
                account.login(),
                account.status(),
                account.personRef() == null ? null : account.personRef().type(),
                account.personRef() == null ? null : account.personRef().id()));
    }
}
