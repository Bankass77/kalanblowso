package ml.kalanblowso.organization.domain.vo;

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
        Id id = new Id(UUID1);
        assertThat(id).hasSameHashCodeAs(id);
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
        assertThat(ids).hasSize(1).contains(new Id(UUID1));
    }

    @Test
    void toStringShouldReturnUuid() {
        assertThat(new Id(UUID1).toString()).hasToString(UUID1.toString());
    }
}
