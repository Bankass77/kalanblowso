package ml.kalanblowso.identityaccess.domain.model;

import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import ml.kalanblowso.identityaccess.domain.vo.PersonRef;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AccountTest {

    @Test
    void shouldBeValidWithoutPersonRef() {
        Account account = new Account(
                new AccountId(UUID.randomUUID()),
                "parent@example.ml",
                AccountStatus.INVITED,
                null);

        assertThat(account.personRef()).isNull();
        assertThat(account.status()).isEqualTo(AccountStatus.INVITED);
    }

    @Test
    void shouldNormalizeLoginToLowercaseTrimmedEmail() {
        Account account = new Account(
                new AccountId(UUID.randomUUID()),
                "  Parent@Example.ML ",
                AccountStatus.ACTIVE,
                new PersonRef("LEARNER", UUID.randomUUID()));

        assertThat(account.login()).isEqualTo("parent@example.ml");
    }

    @Test
    void shouldRejectBlankLogin() {
        AccountId id = new AccountId(UUID.randomUUID());
        assertThatThrownBy(() -> {
            new Account(
                    id, "  ", AccountStatus.INVITED, null);
        })
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectNullStatus() {
        AccountId id = new AccountId(UUID.randomUUID());
        assertThatThrownBy(() -> {
            new Account(
                    id, "a@b.ml", null, null);
        })
                .isInstanceOf(NullPointerException.class);
    }
}
