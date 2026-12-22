package ml.kalanblowso.schoolyear.application.usecases;

import ml.kalanblowso.schoolyear.application.command.CloseSchoolYearCmd;
import ml.kalanblowso.schoolyear.application.port.input.CloseSchoolYearInputPort;
import ml.kalanblowso.schoolyear.application.port.output.SchoolYearRepository;
import ml.kalanblowso.schoolyear.domain.model.SchoolYear;
import ml.kalanblowso.schoolyear.domain.vo.SchoolYearId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CloseSchoolYearServiceTest {

    private static final UUID ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID ETABLISSEMENT_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");

    @Mock
    private SchoolYearRepository repository;

    @InjectMocks
    private CloseSchoolYearInputPort service;

    @Test
    void shouldBlockEditionsAfterClosure() {
        // given une annee scolaire deja fermee (cloturee = true)
        SchoolYear annee = new SchoolYear(
                new SchoolYearId(ID), ETABLISSEMENT_ID,
                "2024-2025", LocalDate.of(2024, 9, 1), LocalDate.of(2024, 12, 20),
                true, true, List.of()
        );
        when(repository.findById(new SchoolYearId(ID))).thenReturn(Optional.of(annee));

        // when tenter de fermer une annee deja fermee
        CloseSchoolYearCmd cmd = new CloseSchoolYearCmd(new SchoolYearId(ID), "cloture de fin d'annee");

        // then refus : les editions sont bloquees apres cloture
        assertThatThrownBy(() -> service.fermer(cmd))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("fermee");

        verify(repository, never()).save(any());
    }
}
