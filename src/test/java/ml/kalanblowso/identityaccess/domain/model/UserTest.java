package ml.kalanblowso.identityaccess.domain.model;

import ml.kalanblowso.identityaccess.domain.vo.UserId;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserTest {

    @Test
    void devraitRejeterIdentifiantNul() {
        assertThatThrownBy(() -> new User(null, "alice", "password", true))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("L'identifiant");
    }

    @Test
    void devraitRejeterLoginVide() {
        UserId userId = new UserId(UUID.randomUUID());
        assertThatThrownBy(() -> {

            new User(userId, "", "password", true);
        })
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Le login est obligatoire");
    }

    @Test
    void devraitCreerUtilisateurValide() {
        UserId id = new UserId(UUID.randomUUID());
        User user = new User(id, "alice", "secret", true);

        assertThat(user.id()).isEqualTo(id);
        assertThat(user.login()).isEqualTo("alice");
        assertThat(user.actif()).isTrue();
    }
}
