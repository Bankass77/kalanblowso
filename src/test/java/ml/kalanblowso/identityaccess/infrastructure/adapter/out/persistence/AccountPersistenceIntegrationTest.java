package ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence;

import ml.kalanblowso.identityaccess.application.port.output.AccountRepository;
import ml.kalanblowso.identityaccess.domain.model.Account;
import ml.kalanblowso.identityaccess.domain.model.AccountStatus;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import ml.kalanblowso.identityaccess.domain.vo.PersonRef;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Test d'integration de la persistence Account (vrai adaptateur JPA contre H2).
 */
@SpringBootTest
@Transactional
class AccountPersistenceIntegrationTest {

    @Autowired
    private AccountRepository repository;

    @Autowired
    private ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.repository.AccountJpaRepository accountJpaRepository;

    @Test
    void savePuisFindByLoginDoitRetournerLeCompte() {
        PersonRef personRef = new PersonRef("LEARNER", UUID.randomUUID());
        repository.save(new Account(
                new AccountId(UUID.randomUUID()), "parent@example.ml", AccountStatus.INVITED, personRef));

        Optional<Account> retrouve = repository.findByLogin("parent@example.ml");

        assertThat(retrouve).isPresent();
        assertThat(retrouve.get().personRef()).isEqualTo(personRef);
        assertThat(retrouve.get().status()).isEqualTo(AccountStatus.INVITED);
    }

    @Test
    void loginDoublonDoitEtreRejeteParLaContrainteUnique() {
        repository.save(new Account(
                new AccountId(UUID.randomUUID()), "double@example.ml", AccountStatus.INVITED, null));

        Account doublon = new Account(
                new AccountId(UUID.randomUUID()), "double@example.ml", AccountStatus.ACTIVE, null);
        assertThatThrownBy(() -> {
            repository.save(doublon);
            accountJpaRepository.flush();
        }).isInstanceOf(DataIntegrityViolationException.class);
    }
}
