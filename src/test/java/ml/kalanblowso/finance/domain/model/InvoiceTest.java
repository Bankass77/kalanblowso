package ml.kalanblowso.finance.domain.model;

import ml.kalanblowso.finance.domain.vo.InvoiceId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InvoiceTest {

    private static final UUID LEARNER_ID = UUID.randomUUID();

    private static final LocalDate DATE_EMISSION = LocalDate.of(2025, 9, 1);
    private static final InvoiceId INVOICE_ID = new InvoiceId(UUID.randomUUID());

    @Test
    void shouldRequireLearnerAndAmount() {
        // given identifiant null
        BigDecimal montantPositif = BigDecimal.valueOf(50000);
        assertThatThrownBy(() -> new Invoice(null, LEARNER_ID, montantPositif,
                InvoiceStatus.EMIS, DATE_EMISSION))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("identifiant");

        // given apprenant null
        assertThatThrownBy(() -> new Invoice(INVOICE_ID, null, BigDecimal.TEN,
                InvoiceStatus.EMIS, DATE_EMISSION))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("apprenant");

        // given
        BigDecimal montantNegatif = BigDecimal.valueOf(-5000);
        // when montant negatif ou nul
        assertThatThrownBy(() -> new Invoice(INVOICE_ID, LEARNER_ID,
                montantNegatif, InvoiceStatus.EMIS, DATE_EMISSION))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("montant");

        assertThatThrownBy(() -> new Invoice(INVOICE_ID, LEARNER_ID, BigDecimal.ZERO,
                InvoiceStatus.EMIS, DATE_EMISSION))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("montant");
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "0.00", "-0.01"})
    void devraitRejeterMontantNonStrictementPositif(String valeur) {

        BigDecimal montant = new BigDecimal(valeur);
        assertThatThrownBy(() -> new Invoice(INVOICE_ID, LEARNER_ID, montant,
                InvoiceStatus.EMIS, DATE_EMISSION))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("montant");
    }
}
