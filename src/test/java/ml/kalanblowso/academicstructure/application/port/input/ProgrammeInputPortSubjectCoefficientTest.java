package ml.kalanblowso.academicstructure.application.port.input;

import ml.kalanblowso.academicstructure.application.command.ConfigureCoefficientCmd;
import ml.kalanblowso.academicstructure.application.command.CreateSubjectCmd;
import ml.kalanblowso.academicstructure.application.command.UpdateSubjectCmd;
import ml.kalanblowso.academicstructure.application.port.output.ProgramLevelRepository;
import ml.kalanblowso.academicstructure.application.port.output.ProgramLevelSubjectRepository;
import ml.kalanblowso.academicstructure.application.port.output.ProgramRepository;
import ml.kalanblowso.academicstructure.application.port.output.SubjectRepository;
import ml.kalanblowso.academicstructure.api.SubjectTimetableUsagePort;
import ml.kalanblowso.academicstructure.domain.model.Program;
import ml.kalanblowso.academicstructure.domain.model.ProgramLevel;
import ml.kalanblowso.academicstructure.domain.model.ProgramLevelSubject;
import ml.kalanblowso.academicstructure.domain.model.Subject;
import ml.kalanblowso.academicstructure.domain.vo.ProgramId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class ProgrammeInputPortSubjectCoefficientTest {

    private final ProgramRepository programRepository = mock(ProgramRepository.class);
    private final ProgramLevelRepository programLevelRepository = mock(ProgramLevelRepository.class);
    private final ProgramLevelSubjectRepository plsRepository = mock(ProgramLevelSubjectRepository.class);
    private final SubjectRepository subjectRepository = mock(SubjectRepository.class);
    private final SubjectTimetableUsagePort subjectTimetableUsagePort = mock(SubjectTimetableUsagePort.class);

    private final ProgrammeInputPort service = new ProgrammeInputPort(
            programRepository, programLevelRepository, plsRepository, subjectRepository, subjectTimetableUsagePort);

    private static final UUID ETAB = UUID.fromString("11111111-1111-1111-1111-111111111001");
    private static final UUID ETAB_B = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final UUID PROGRAM_ID = UUID.randomUUID();
    private static final UUID LEVEL_ID = UUID.randomUUID();
    private static final UUID SUBJECT_ID = UUID.randomUUID();

    private Subject unSubject(boolean actif) {
        Subject s = mock(Subject.class);
        when(s.id()).thenReturn(SUBJECT_ID);
        when(s.code()).thenReturn("MATH");
        when(s.libelle()).thenReturn("Math");
        when(s.obligatoire()).thenReturn(true);
        when(s.actif()).thenReturn(actif);
        when(s.etablissementId()).thenReturn(ETAB);
        when(s.coefficient()).thenReturn(2.0);
        return s;
    }

    private Subject unSubjectEtabB() {
        Subject s = mock(Subject.class);
        when(s.id()).thenReturn(SUBJECT_ID);
        when(s.code()).thenReturn("MATH");
        when(s.etablissementId()).thenReturn(ETAB_B);
        when(s.actif()).thenReturn(true);
        return s;
    }

    /* ---------- creerMatiere ---------- */

    @Test
    void creerMatiere_persisteEtNormaliseCodeMajuscules() {
        when(subjectRepository.findByEtablissementAndCode(ETAB, "MATH")).thenReturn(Optional.empty());

        UUID id = service.creerMatiere(new CreateSubjectCmd(ETAB, "math", "Mathématiques", true, true));

        assertThat(id).isNotNull();
        verify(subjectRepository).save(argThat(s ->
                s.code().equals("MATH")
                        && s.etablissementId().equals(ETAB)
                        && s.actif()
        ));
    }

    @Test
    void creerMatiere_codeEnDouble_refuse() {
        Subject existant = unSubject(true);
        when(subjectRepository.findByEtablissementAndCode(ETAB, "MATH")).thenReturn(Optional.of(existant));

        assertThatThrownBy(() -> service.creerMatiere(new CreateSubjectCmd(ETAB, "math", "Maths", true, true)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("existe deja");
    }

    /* ---------- modifierMatiere ---------- */

    @Test
    void modifierMatiere_metAJour() {
        Subject existant = unSubject(true);
        when(subjectRepository.findById(SUBJECT_ID)).thenReturn(Optional.of(existant));
        when(subjectRepository.findByEtablissementAndCode(ETAB, "NEW")).thenReturn(Optional.empty());

        service.modifierMatiere(new UpdateSubjectCmd(SUBJECT_ID, "new", "New", false, true));

        verify(subjectRepository).save(argThat(s ->
                s.code().equals("NEW")
                        && !s.obligatoire()
                        && s.id().equals(SUBJECT_ID)
        ));
    }

    @Test
    void modifierMatiere_codeEnDoubleChezAutre_refuse() {
        UUID autreId = UUID.randomUUID();
        Subject existant = unSubject(true);
        Subject autre = mock(Subject.class);
        when(autre.id()).thenReturn(autreId);
        when(autre.code()).thenReturn("DOUBLE");
        when(autre.etablissementId()).thenReturn(ETAB);
        when(subjectRepository.findById(SUBJECT_ID)).thenReturn(Optional.of(existant));
        when(subjectRepository.findByEtablissementAndCode(ETAB, "DOUBLE")).thenReturn(Optional.of(autre));

        assertThatThrownBy(() -> service.modifierMatiere(new UpdateSubjectCmd(SUBJECT_ID, "double", "Double", true, true)))
                .isInstanceOf(IllegalStateException.class);
    }

    /* ---------- supprimerMatiere ---------- */

    @Test
    void supprimerMatiere_nonLiee_supprime() {
        Subject s = unSubject(true);
        when(subjectRepository.findById(SUBJECT_ID)).thenReturn(Optional.of(s));
        when(plsRepository.existsBySubjectId(SUBJECT_ID)).thenReturn(false);

        service.supprimerMatiere(SUBJECT_ID);

        verify(subjectRepository).deleteById(SUBJECT_ID);
    }

    @Test
    void supprimerMatiere_liee_refuse() {
        Subject s = unSubject(true);
        when(subjectRepository.findById(SUBJECT_ID)).thenReturn(Optional.of(s));
        when(plsRepository.existsBySubjectId(SUBJECT_ID)).thenReturn(true);

        assertThatThrownBy(() -> service.supprimerMatiere(SUBJECT_ID))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("liee");
        verify(subjectRepository, never()).deleteById(any());
    }

    @Test
    void supprimerMatiere_utiliseeParCreneau_refuse() {
        Subject s = unSubject(true);
        when(subjectRepository.findById(SUBJECT_ID)).thenReturn(Optional.of(s));
        when(plsRepository.existsBySubjectId(SUBJECT_ID)).thenReturn(false);
        when(subjectTimetableUsagePort.isUsedByTimetable(SUBJECT_ID)).thenReturn(true);

        assertThatThrownBy(() -> service.supprimerMatiere(SUBJECT_ID))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("creneau");
        verify(subjectRepository, never()).deleteById(any());
    }

    /* ---------- configurerCoefficient ---------- */

    @Test
    void configurerCoefficient_creeLiaison() {
        Program program = new Program(new ProgramId(PROGRAM_ID), "COL", "College", ETAB.toString(), true);
        ProgramLevel level = new ProgramLevel(LEVEL_ID, new ProgramId(PROGRAM_ID), "3e", 3, true);
        Subject subject = unSubject(true);

        when(programRepository.findById(new ProgramId(PROGRAM_ID))).thenReturn(Optional.of(program));
        when(programLevelRepository.findById(LEVEL_ID)).thenReturn(Optional.of(level));
        when(subjectRepository.findById(SUBJECT_ID)).thenReturn(Optional.of(subject));
        when(plsRepository.findByProgramLevelAndSubject(LEVEL_ID, SUBJECT_ID)).thenReturn(Optional.empty());

        service.configurerCoefficient(new ConfigureCoefficientCmd(PROGRAM_ID, LEVEL_ID, SUBJECT_ID, BigDecimal.valueOf(3)));

        verify(plsRepository).save(argThat(pls ->
                pls.programLevelId().equals(LEVEL_ID)
                        && pls.subjectId().equals(SUBJECT_ID)
                        && pls.coefficient().compareTo(BigDecimal.valueOf(3)) == 0
        ));
    }

    @Test
    void configurerCoefficient_metAJourLiaisonExistante() {
        UUID liaisonId = UUID.randomUUID();
        Program program = new Program(new ProgramId(PROGRAM_ID), "COL", "College", ETAB.toString(), true);
        ProgramLevel level = new ProgramLevel(LEVEL_ID, new ProgramId(PROGRAM_ID), "3e", 3, true);
        Subject subject = unSubject(true);

        when(programRepository.findById(new ProgramId(PROGRAM_ID))).thenReturn(Optional.of(program));
        when(programLevelRepository.findById(LEVEL_ID)).thenReturn(Optional.of(level));
        when(subjectRepository.findById(SUBJECT_ID)).thenReturn(Optional.of(subject));
        when(plsRepository.findByProgramLevelAndSubject(LEVEL_ID, SUBJECT_ID)).thenReturn(Optional.of(
                new ProgramLevelSubject(liaisonId, LEVEL_ID, SUBJECT_ID, BigDecimal.ONE)
        ));

        service.configurerCoefficient(new ConfigureCoefficientCmd(PROGRAM_ID, LEVEL_ID, SUBJECT_ID, BigDecimal.valueOf(5)));

        verify(plsRepository).save(argThat(pls ->
                pls.id().equals(liaisonId)
                        && pls.coefficient().compareTo(BigDecimal.valueOf(5)) == 0
        ));
    }

    @Test
    void configurerCoefficient_coefficientNulOuNegatif_refuse() {
        assertThatThrownBy(() -> service.configurerCoefficient(new ConfigureCoefficientCmd(
                PROGRAM_ID, LEVEL_ID, SUBJECT_ID, BigDecimal.ZERO)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("strictement positif");

        assertThatThrownBy(() -> service.configurerCoefficient(new ConfigureCoefficientCmd(
                PROGRAM_ID, LEVEL_ID, SUBJECT_ID, BigDecimal.valueOf(-1))))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void configurerCoefficient_matiereAutreEtablissement_refuse() {
        Program program = new Program(new ProgramId(PROGRAM_ID), "COL", "College", ETAB.toString(), true);
        ProgramLevel level = new ProgramLevel(LEVEL_ID, new ProgramId(PROGRAM_ID), "3e", 3, true);
        Subject subject = unSubjectEtabB();

        when(programRepository.findById(new ProgramId(PROGRAM_ID))).thenReturn(Optional.of(program));
        when(programLevelRepository.findById(LEVEL_ID)).thenReturn(Optional.of(level));
        when(subjectRepository.findById(SUBJECT_ID)).thenReturn(Optional.of(subject));

        assertThatThrownBy(() -> service.configurerCoefficient(new ConfigureCoefficientCmd(
                PROGRAM_ID, LEVEL_ID, SUBJECT_ID, BigDecimal.ONE)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("meme etablissement");
    }

    @Test
    void configurerCoefficient_matiereInactive_refuse() {
        Program program = new Program(new ProgramId(PROGRAM_ID), "COL", "College", ETAB.toString(), true);
        ProgramLevel level = new ProgramLevel(LEVEL_ID, new ProgramId(PROGRAM_ID), "3e", 3, true);
        Subject subject = unSubject(false);

        when(programRepository.findById(new ProgramId(PROGRAM_ID))).thenReturn(Optional.of(program));
        when(programLevelRepository.findById(LEVEL_ID)).thenReturn(Optional.of(level));
        when(subjectRepository.findById(SUBJECT_ID)).thenReturn(Optional.of(subject));

        assertThatThrownBy(() -> service.configurerCoefficient(new ConfigureCoefficientCmd(
                PROGRAM_ID, LEVEL_ID, SUBJECT_ID, BigDecimal.ONE)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("inactive");
    }

    /* ---------- listerCoefficients ---------- */

    @Test
    void listerCoefficients_parNiveau() {
        when(plsRepository.findByProgramLevelId(LEVEL_ID)).thenReturn(List.of(
                new ProgramLevelSubject(UUID.randomUUID(), LEVEL_ID, SUBJECT_ID, BigDecimal.valueOf(3))
        ));

        var res = service.listerCoefficients(LEVEL_ID);

        assertThat(res).hasSize(1);
        assertThat(res.get(0).coefficient()).isEqualByComparingTo(BigDecimal.valueOf(3));
    }

    /* ---------- supprimerCoefficient ---------- */

    @Test
    void supprimerCoefficient_supprimeLiaison() {
        UUID liaisonId = UUID.randomUUID();
        when(plsRepository.findByProgramLevelAndSubject(LEVEL_ID, SUBJECT_ID)).thenReturn(Optional.of(
                new ProgramLevelSubject(liaisonId, LEVEL_ID, SUBJECT_ID, BigDecimal.ONE)
        ));

        service.supprimerCoefficient(LEVEL_ID, SUBJECT_ID);

        verify(plsRepository).deleteById(liaisonId);
    }

    @Test
    void supprimerCoefficient_introuvable_refuse() {
        when(plsRepository.findByProgramLevelAndSubject(LEVEL_ID, SUBJECT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.supprimerCoefficient(LEVEL_ID, SUBJECT_ID))
                .isInstanceOf(IllegalArgumentException.class);
    }

    /* ---------- listerMatieres ---------- */

    @Test
    void listerMatieres_parEtablissement() {
        Subject s = unSubject(true);
        when(subjectRepository.findByEtablissementId(ETAB)).thenReturn(List.of(s));

        var res = service.listerMatieres(ETAB.toString());

        assertThat(res).hasSize(1);
        assertThat(res.get(0).code()).isEqualTo("MATH");
    }
}
