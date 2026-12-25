package ml.kalanblowso.studentregistry.application.usecases;

import ml.kalanblowso.studentregistry.api.LearnerView;
import ml.kalanblowso.studentregistry.application.port.input.StudentRegistryInputPort;
import ml.kalanblowso.studentregistry.application.port.output.GuardianRepository;
import ml.kalanblowso.studentregistry.application.port.output.LearnerRepository;
import ml.kalanblowso.studentregistry.domain.model.Guardian;
import ml.kalanblowso.studentregistry.domain.model.Learner;
import ml.kalanblowso.studentregistry.domain.model.Person;
import ml.kalanblowso.studentregistry.domain.vo.LearnerId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FindLearnersForGuardianTest {

    @Mock
    private LearnerRepository learnerRepository;
    @Mock
    private GuardianRepository guardianRepository;
    @InjectMocks
    private StudentRegistryInputPort service;

    @Test
    void returnsLearnersLinkedToGuardianPersonRef() {
        UUID guardianId = UUID.randomUUID();
        UUID personRefId = UUID.randomUUID();
        UUID learnerId = UUID.randomUUID();
        Guardian guardian = new Guardian(guardianId, "Nom", "Prenom", "tel", "mail", true, "ACCOUNT", personRefId);
        Learner learner = new Learner(new LearnerId(learnerId), new Person(UUID.randomUUID(), "A", "B"), "MAT-1", true, Set.of(guardianId));

        when(guardianRepository.findByPersonRefTypeAndPersonRefId("ACCOUNT", personRefId)).thenReturn(Optional.of(guardian));
        when(learnerRepository.findAllByGuardianId(guardianId)).thenReturn(List.of(learner));

        List<LearnerView> result = service.findLearnersForGuardian("ACCOUNT", personRefId);

        assertThat(result).containsExactly(new LearnerView(learnerId, "MAT-1", true));
    }

    @Test
    void returnsEmptyWhenGuardianNotFound() {
        UUID personRefId = UUID.randomUUID();
        when(guardianRepository.findByPersonRefTypeAndPersonRefId("ACCOUNT", personRefId)).thenReturn(Optional.empty());

        List<LearnerView> result = service.findLearnersForGuardian("ACCOUNT", personRefId);

        assertThat(result).isEmpty();
    }
}
