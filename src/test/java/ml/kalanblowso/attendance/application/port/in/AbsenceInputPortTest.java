package ml.kalanblowso.attendance.application.port.in;

import ml.kalanblowso.attendance.application.port.output.AbsenceDeclarationOutputPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AbsenceInputPortTest {

    @Mock
    AbsenceDeclarationOutputPort outputPort;

    @InjectMocks
    AbsenceInputPort inputPort;

    @Test
    void listerAbsencesPourApprenantNeRetourneQueCellesDeLapprenant() {
        UUID learnerId = UUID.randomUUID();
        UUID otherLearnerId = UUID.randomUUID();
        AbsenceUseCase.AbsenceView mine = new AbsenceUseCase.AbsenceView(
                UUID.randomUUID().toString(), UUID.randomUUID().toString(), learnerId.toString(), "ABSENT", "2026-09-01");
        when(outputPort.findByLearnerId(learnerId)).thenReturn(List.of(mine));

        List<AbsenceUseCase.AbsenceView> result = inputPort.listerAbsencesPourApprenant(learnerId);

        assertThat(result).containsExactly(mine);
        assertThat(result).noneMatch(v -> v.learnerId().equals(otherLearnerId.toString()));
        verify(outputPort).findByLearnerId(learnerId);
    }
}
