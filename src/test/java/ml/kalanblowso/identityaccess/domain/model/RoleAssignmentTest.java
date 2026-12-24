package ml.kalanblowso.identityaccess.domain.model;

import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class RoleAssignmentTest {

    private final RoleAssignment assignment = new RoleAssignment(
            new AccountId(UUID.randomUUID()),
            "DIRECTEUR",
            "ETABLISSEMENT",
            "ETAB-A",
            LocalDate.of(2026, 1, 1),
            LocalDate.of(2026, 12, 31));

    @Test
    void shouldCoverOwnScopeWithinValidity() {
        assertThat(assignment.covers("ETABLISSEMENT", "ETAB-A", LocalDate.of(2026, 6, 1))).isTrue();
    }

    @Test
    void shouldNotCoverAnotherEstablishmentOrGroup() {
        assertThat(assignment.covers("ETABLISSEMENT", "ETAB-B", LocalDate.of(2026, 6, 1))).isFalse();
        assertThat(assignment.covers("GROUPE", "ETAB-A", LocalDate.of(2026, 6, 1))).isFalse();
    }

    @Test
    void shouldNotCoverOutsideValidityWindow() {
        assertThat(assignment.covers("ETABLISSEMENT", "ETAB-A", LocalDate.of(2025, 12, 31))).isFalse();
        assertThat(assignment.covers("ETABLISSEMENT", "ETAB-A", LocalDate.of(2027, 1, 1))).isFalse();
    }
}
