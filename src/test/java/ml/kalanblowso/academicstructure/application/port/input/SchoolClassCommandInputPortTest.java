package ml.kalanblowso.academicstructure.application.port.input;

import ml.kalanblowso.academicstructure.application.command.CreateSchoolClassCmd;
import ml.kalanblowso.academicstructure.application.command.UpdateSchoolClassCmd;
import ml.kalanblowso.academicstructure.application.port.output.ProgramLevelRepository;
import ml.kalanblowso.academicstructure.application.port.output.ProgramRepository;
import ml.kalanblowso.academicstructure.application.port.output.SchoolClassConstraints;
import ml.kalanblowso.academicstructure.application.port.output.SchoolClassRepository;
import ml.kalanblowso.academicstructure.domain.model.SchoolClass;
import ml.kalanblowso.academicstructure.domain.vo.SchoolClassId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class SchoolClassCommandInputPortTest {

    SchoolClassRepository schoolClassRepository = mock(SchoolClassRepository.class);
    ProgramLevelRepository programLevelRepository = mock(ProgramLevelRepository.class);
    ProgramRepository programRepository = mock(ProgramRepository.class);
    SchoolClassConstraints constraints = mock(SchoolClassConstraints.class);
    SchoolClassCommandInputPort service;

    UUID etabA = UUID.fromString("11111111-1111-1111-1111-111111111001");
    UUID etabB = UUID.fromString("22222222-2222-2222-2222-222222222222");
    UUID yearA = UUID.fromString("11111111-1111-1111-1111-111111111002");
    UUID yearB = UUID.fromString("11111111-1111-1111-1111-111111111003");
    UUID classId = UUID.fromString("33333333-3333-3333-3333-333333333333");

    @BeforeEach
    void setUp() {
        service = new SchoolClassCommandInputPort(schoolClassRepository, programLevelRepository, programRepository, constraints);
    }

    @Test
    void update_refuseAnneeScolaireAutreEtablissement() {
        when(schoolClassRepository.findById(new SchoolClassId(classId))).thenReturn(Optional.of(
                new SchoolClass(new SchoolClassId(classId), etabA, "6A", 6, true, yearA, 30, null)));
        when(constraints.findSchoolYearEtablissementId(yearB)).thenReturn(Optional.of(etabB));

        assertThatThrownBy(() -> service.update(new UpdateSchoolClassCmd(
                classId, etabA, "6A", 6, true, yearB, 30, null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("année scolaire");
    }

    @Test
    void update_refuseCapaciteInferieureAuxInscrits() {
        when(schoolClassRepository.findById(new SchoolClassId(classId))).thenReturn(Optional.of(
                new SchoolClass(new SchoolClassId(classId), etabA, "6A", 6, true, yearA, 30, null)));
        when(constraints.findSchoolYearEtablissementId(yearA)).thenReturn(Optional.of(etabA));
        when(constraints.countActiveEnrollments(classId)).thenReturn(12L);

        assertThatThrownBy(() -> service.update(new UpdateSchoolClassCmd(
                classId, etabA, "6A", 6, true, yearA, 10, null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("inscrits actifs");
        verify(schoolClassRepository, never()).save(any());
    }

    @Test
    void update_accepteCapaciteEgaleAuxInscrits() {
        when(schoolClassRepository.findById(new SchoolClassId(classId))).thenReturn(Optional.of(
                new SchoolClass(new SchoolClassId(classId), etabA, "6A", 6, true, yearA, 30, null)));
        when(constraints.findSchoolYearEtablissementId(yearA)).thenReturn(Optional.of(etabA));
        when(constraints.countActiveEnrollments(classId)).thenReturn(10L);

        assertThatCode(() -> service.update(new UpdateSchoolClassCmd(
                classId, etabA, "6A", 6, true, yearA, 10, null))).doesNotThrowAnyException();
        verify(schoolClassRepository).save(any());
    }
}
