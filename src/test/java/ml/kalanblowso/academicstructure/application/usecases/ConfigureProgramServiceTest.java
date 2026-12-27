package ml.kalanblowso.academicstructure.application.usecases;

import ml.kalanblowso.academicstructure.application.command.ConfigureCoefficientCmd;
import ml.kalanblowso.academicstructure.application.command.CreateProgramCmd;
import ml.kalanblowso.academicstructure.application.command.CreateProgramLevelCmd;
import ml.kalanblowso.academicstructure.application.command.UpdateProgramCmd;
import ml.kalanblowso.academicstructure.application.command.UpdateProgramLevelCmd;
import ml.kalanblowso.academicstructure.application.port.input.ProgrammeInputPort;
import ml.kalanblowso.academicstructure.application.port.output.ProgramLevelRepository;
import ml.kalanblowso.academicstructure.application.port.output.ProgramLevelSubjectRepository;
import ml.kalanblowso.academicstructure.application.port.output.ProgramRepository;
import ml.kalanblowso.academicstructure.application.port.output.SubjectRepository;
import ml.kalanblowso.academicstructure.domain.model.Program;
import ml.kalanblowso.academicstructure.domain.model.ProgramLevel;
import ml.kalanblowso.academicstructure.domain.vo.ProgramId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConfigureProgramServiceTest {

    @Mock
    private ProgramRepository programRepository;
    @Mock
    private ProgramLevelRepository programLevelRepository;
    @Mock
    private ProgramLevelSubjectRepository programLevelSubjectRepository;
    @Mock
    private SubjectRepository subjectRepository;

    @InjectMocks
    private ProgrammeInputPort service;

    @Test
    void devraitRejeterCoefficientNonPositif() {
        ConfigureCoefficientCmd cmd = new ConfigureCoefficientCmd(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), BigDecimal.ZERO
        );

        assertThatThrownBy(() -> service.configurerCoefficient(cmd))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Le coefficient doit etre strictement positif");

        verify(programRepository, never()).save(any());
    }

    @Test
    void creerProgramme_persiste() {
        var cmd = new CreateProgramCmd("etab-1", "COLLEGE", "Collège");
        ProgramId id = service.creerProgramme(cmd);

        assertThat(id).isNotNull();
        ArgumentCaptor<Program> captor = ArgumentCaptor.forClass(Program.class);
        verify(programRepository).save(captor.capture());
        assertThat(captor.getValue().code()).isEqualTo("COLLEGE");
        assertThat(captor.getValue().etablissementId()).isEqualTo("etab-1");
        assertThat(captor.getValue().actif()).isTrue();
    }

    @Test
    void modifierProgramme_metAJour() {
        UUID id = UUID.randomUUID();
        when(programRepository.findById(new ProgramId(id)))
                .thenReturn(Optional.of(new Program(new ProgramId(id), "OLD", "Old", "etab-1", true)));

        service.modifierProgramme(new UpdateProgramCmd(id, "NEW", "New", "etab-1", false));

        ArgumentCaptor<Program> captor = ArgumentCaptor.forClass(Program.class);
        verify(programRepository).save(captor.capture());
        assertThat(captor.getValue().code()).isEqualTo("NEW");
        assertThat(captor.getValue().actif()).isFalse();
    }

    @Test
    void supprimerProgramme_supprime() {
        UUID id = UUID.randomUUID();
        when(programLevelRepository.findByProgramId(id)).thenReturn(List.of());
        service.supprimerProgramme(id);
        verify(programRepository).deleteById(id);
    }

    @Test
    void supprimerProgramme_refuseSiNiveaux() {
        UUID id = UUID.randomUUID();
        when(programLevelRepository.findByProgramId(id))
                .thenReturn(List.of(new ProgramLevel(UUID.randomUUID(), new ProgramId(id), "3e", 3, true)));
        assertThatThrownBy(() -> service.supprimerProgramme(id))
                .isInstanceOf(IllegalStateException.class);
        verify(programRepository, never()).deleteById(any());
    }

    @Test
    void listerProgrammes_parEtablissement() {
        when(programRepository.findByEtablissementId("etab-1"))
                .thenReturn(List.of(new Program(new ProgramId(UUID.randomUUID()), "C", "College", "etab-1", true)));

        var res = service.listerProgrammes("etab-1");

        assertThat(res).hasSize(1);
        assertThat(res.get(0).code()).isEqualTo("C");
    }

    @Test
    void ajouterNiveau_persiste() {
        UUID programId = UUID.randomUUID();
        when(programRepository.findById(new ProgramId(programId)))
                .thenReturn(Optional.of(new Program(new ProgramId(programId), "C", "College", "etab-1", true)));
        when(programLevelRepository.existsByProgramIdAndOrdre(programId, 3)).thenReturn(false);

        ProgramLevel level = service.ajouterNiveau(new CreateProgramLevelCmd(programId, "3e", 3));

        assertThat(level.libelle()).isEqualTo("3e");
        assertThat(level.ordre()).isEqualTo(3);
        verify(programLevelRepository).save(any(ProgramLevel.class));
    }

    @Test
    void ajouterNiveau_refuseDoublonOrdre() {
        UUID programId = UUID.randomUUID();
        when(programRepository.findById(new ProgramId(programId)))
                .thenReturn(Optional.of(new Program(new ProgramId(programId), "C", "College", "etab-1", true)));
        when(programLevelRepository.existsByProgramIdAndOrdre(programId, 3)).thenReturn(true);

        assertThatThrownBy(() -> service.ajouterNiveau(new CreateProgramLevelCmd(programId, "3e", 3)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("ordre");

        verify(programLevelRepository, never()).save(any());
    }

    @Test
    void modifierNiveau_metAJour() {
        UUID levelId = UUID.randomUUID();
        UUID programId = UUID.randomUUID();
        when(programLevelRepository.findById(levelId))
                .thenReturn(Optional.of(new ProgramLevel(levelId, new ProgramId(programId), "3e", 3, true)));
        when(programLevelRepository.existsByProgramIdAndOrdre(programId, 4)).thenReturn(false);

        service.modifierNiveau(new UpdateProgramLevelCmd(levelId, programId, "4e", 4, true));

        ArgumentCaptor<ProgramLevel> captor = ArgumentCaptor.forClass(ProgramLevel.class);
        verify(programLevelRepository).save(captor.capture());
        assertThat(captor.getValue().libelle()).isEqualTo("4e");
        assertThat(captor.getValue().ordre()).isEqualTo(4);
    }

    @Test
    void supprimerNiveau_supprime() {
        UUID levelId = UUID.randomUUID();
        UUID programId = UUID.randomUUID();
        when(programLevelRepository.findById(levelId))
                .thenReturn(Optional.of(new ProgramLevel(levelId, new ProgramId(programId), "3e", 3, true)));

        service.supprimerNiveau(programId, levelId);

        verify(programLevelRepository).deleteById(levelId);
    }

    @Test
    void supprimerNiveau_introuvable_declencheErreur() {
        UUID levelId = UUID.randomUUID();
        when(programLevelRepository.findById(levelId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.supprimerNiveau(UUID.randomUUID(), levelId))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void modifierNiveau_refuseAutreProgramme() {
        UUID levelId = UUID.randomUUID();
        UUID programId = UUID.randomUUID();
        UUID otherProgram = UUID.randomUUID();
        when(programLevelRepository.findById(levelId))
                .thenReturn(Optional.of(new ProgramLevel(levelId, new ProgramId(programId), "3e", 3, true)));

        assertThatThrownBy(() -> service.modifierNiveau(new UpdateProgramLevelCmd(levelId, otherProgram, "3e", 3, true)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("n'appartient pas");
        verify(programLevelRepository, never()).save(any());
    }

    @Test
    void supprimerNiveau_refuseAutreProgramme() {
        UUID levelId = UUID.randomUUID();
        UUID programId = UUID.randomUUID();
        when(programLevelRepository.findById(levelId))
                .thenReturn(Optional.of(new ProgramLevel(levelId, new ProgramId(programId), "3e", 3, true)));

        assertThatThrownBy(() -> service.supprimerNiveau(UUID.randomUUID(), levelId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("n'appartient pas");
        verify(programLevelRepository, never()).deleteById(any());
    }

    @Test
    void listerNiveaux_parProgramme() {
        UUID programId = UUID.randomUUID();
        when(programLevelRepository.findByProgramId(programId))
                .thenReturn(List.of(new ProgramLevel(UUID.randomUUID(), new ProgramId(programId), "3e", 3, true)));

        var res = service.listerNiveaux(programId);

        assertThat(res).hasSize(1);
        assertThat(res.get(0).ordre()).isEqualTo(3);
    }
}
