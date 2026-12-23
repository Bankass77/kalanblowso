package ml.kalanblowso.studentregistry.application.usecases;

import ml.kalanblowso.studentregistry.application.command.LinkGuardianCmd;
import ml.kalanblowso.studentregistry.application.port.input.StudentRegistryInputPort;
import ml.kalanblowso.studentregistry.application.port.output.GuardianRepository;
import ml.kalanblowso.studentregistry.application.port.output.LearnerRepository;
import ml.kalanblowso.studentregistry.domain.model.Guardian;
import ml.kalanblowso.studentregistry.domain.model.Learner;
import ml.kalanblowso.studentregistry.domain.model.LearnerIntrouvableException;
import ml.kalanblowso.studentregistry.domain.model.Person;
import ml.kalanblowso.studentregistry.domain.vo.LearnerId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LinkGuardianServiceTest {

    @Mock
    private LearnerRepository learnerRepository;

    @Mock
    private GuardianRepository guardianRepository;

    @InjectMocks
    private StudentRegistryInputPort service;

    private static final LearnerId LEARNER_ID = new LearnerId(UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"));
    private static final UUID GUARDIAN_ID = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb");

    @Test
    void devraitRejeterLearnerInexistant() {
        when(learnerRepository.findById(LEARNER_ID)).thenReturn(Optional.empty());

        LinkGuardianCmd cmd = new LinkGuardianCmd(
                LEARNER_ID, GUARDIAN_ID,
                "Jean", "Dupont",
                "pere", "0123456789", "pere@exemple.ml", true,
                UUID.randomUUID(), "creation", "CREATE"
        );

        assertThatThrownBy(() -> service.associerResponsable(cmd))
                .isInstanceOf(LearnerIntrouvableException.class)
                .hasMessageContaining("Learner introuvable");

        verify(guardianRepository, never()).save(any());
        verify(learnerRepository, never()).save(any());
    }

    @Test
    void devraitAssocierNouveauResponsable() {
        Learner learner = new Learner(
                LEARNER_ID, new Person(UUID.randomUUID(), "Jean", "Apprenant"), "MAT-001", true
        );
        when(learnerRepository.findById(LEARNER_ID)).thenReturn(Optional.of(learner));
        when(guardianRepository.findById(GUARDIAN_ID)).thenReturn(Optional.empty());

        LinkGuardianCmd cmd = new LinkGuardianCmd(
                LEARNER_ID, GUARDIAN_ID,
                "Marie", "Martin",
                "mere", "0123456789", "marie@exemple.ml", true,
                UUID.randomUUID(), "creation", "CREATE"
        );

        service.associerResponsable(cmd);

        verify(guardianRepository).save(argThat(g ->
                g.id().equals(GUARDIAN_ID)
                        && "Marie".equals(g.nom())
                        && "Martin".equals(g.prenoms())));
        ArgumentCaptor<Learner> captor = ArgumentCaptor.forClass(Learner.class);
        verify(learnerRepository).save(captor.capture());
        assertThat(captor.getValue().responsableIds()).contains(GUARDIAN_ID);
    }

    @Test
    void neSauvegardePasDeuxFoisResponsableExistant() {
        Learner learner = new Learner(
                LEARNER_ID, new Person(UUID.randomUUID(), "Jean", "Apprenant"), "MAT-001", true
        );
        Guardian existant = new Guardian(GUARDIAN_ID, "Marie", "Martin", "0123456789", "marie@exemple.ml", true);
        when(learnerRepository.findById(LEARNER_ID)).thenReturn(Optional.of(learner));
        when(guardianRepository.findById(GUARDIAN_ID)).thenReturn(Optional.of(existant));

        LinkGuardianCmd cmd = new LinkGuardianCmd(
                LEARNER_ID, GUARDIAN_ID,
                "Marie", "Martin",
                "mere", "0123456789", "marie@exemple.ml", true,
                UUID.randomUUID(), "creation", "CREATE"
        );

        service.associerResponsable(cmd);

        verify(guardianRepository, never()).save(any());
        ArgumentCaptor<Learner> captor = ArgumentCaptor.forClass(Learner.class);
        verify(learnerRepository).save(captor.capture());
        assertThat(captor.getValue().responsableIds()).contains(GUARDIAN_ID);
    }
}
