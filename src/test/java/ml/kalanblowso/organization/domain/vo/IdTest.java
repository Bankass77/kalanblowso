package ml.kalanblowso.organization.domain.vo;

import ml.kalanblowso.organization.domain.vo.Id;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class IdTest {

    private static final UUID UUID1 = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID UUID2 = UUID.fromString("22222222-2222-2222-2222-222222222222");

    @Test
    void shouldBeEqualForSameUuid() {
        assertThat(new Id(UUID1)).isEqualTo(new Id(UUID1));
        assertThat(new Id(UUID1)).isNotEqualTo(new Id(UUID2));
    }

    @Test
    void shouldHaveConsistentHashCode() {
        assertThat(new Id(UUID1).hashCode()).isEqualTo(new Id(UUID1).hashCode());
    }

    @Test
    void shouldRejectNull() {
        assertThatThrownBy(() -> new Id(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldBeUsableInSet() {
        Set<Id> ids = new HashSet<>();
        ids.add(new Id(UUID1));
        ids.add(new Id(UUID1));
        assertThat(ids).hasSize(1);
        assertThat(ids.contains(new Id(UUID1))).isTrue();
    }

    @Test
    void toStringShouldReturnUuid() {
        assertThat(new Id(UUID1).toString()).isEqualTo(UUID1.toString());
    }
}
