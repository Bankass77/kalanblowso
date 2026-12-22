package ml.kalanblowso.academicstructure.application.usecases;

import ml.kalanblowso.academicstructure.application.command.ConfigureCoefficientCmd;
import ml.kalanblowso.academicstructure.application.port.input.ProgrammeInputPort;
import ml.kalanblowso.academicstructure.application.port.output.ProgramRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ConfigureProgramServiceTest {

    @Mock
    private ProgramRepository programRepository;

    @InjectMocks
    private ProgrammeInputPort service;

    @Test
    void devraitRejeterCoefficientNonPositif() {
        // given coefficient <= 0
        ConfigureCoefficientCmd cmd = new ConfigureCoefficientCmd(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), BigDecimal.ZERO
        );

        // when configurer coefficient
        // then IllegalArgumentException sur le coefficient, aucune persistence
        assertThatThrownBy(() -> service.configurerCoefficient(cmd))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Le coefficient doit etre positif");

        verify(programRepository, never()).save(any());
    }
}
