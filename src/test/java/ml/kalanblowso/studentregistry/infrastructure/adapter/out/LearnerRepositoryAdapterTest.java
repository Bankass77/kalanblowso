package ml.kalanblowso.studentregistry.infrastructure.adapter.out;

import ml.kalanblowso.studentregistry.domain.model.Guardian;
import ml.kalanblowso.studentregistry.domain.model.Learner;
import ml.kalanblowso.studentregistry.domain.model.Person;
import ml.kalanblowso.studentregistry.domain.vo.LearnerId;
import ml.kalanblowso.studentregistry.infrastructure.adapter.out.persistence.jpa.entity.GuardianEntity;
import ml.kalanblowso.studentregistry.infrastructure.adapter.out.persistence.jpa.entity.LearnerEntity;
import ml.kalanblowso.studentregistry.infrastructure.adapter.out.persistence.jpa.entity.LearnerGuardianEntity;
import ml.kalanblowso.studentregistry.infrastructure.adapter.out.persistence.jpa.repository.GuardianJpaRepository;
import ml.kalanblowso.studentregistry.infrastructure.adapter.out.persistence.jpa.repository.LearnerGuardianJpaRepository;
import ml.kalanblowso.studentregistry.infrastructure.adapter.out.persistence.jpa.repository.LearnerJpaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LearnerRepositoryAdapterTest {

    @Mock
    private LearnerJpaRepository learnerJpaRepository;
    @Mock
    private GuardianJpaRepository guardianJpaRepository;
    @Mock
    private LearnerGuardianJpaRepository learnerGuardianJpaRepository;

    @InjectMocks
    private LearnerRepositoryAdapter adapter;

    @Test
    void saveGuardian_persistsGuardianEntityWithAllFields() {
        UUID id = UUID.randomUUID();
        Guardian guardian = new Guardian(id, "Dupont", "Marie", "0102", "m@ex.ml", true);

        adapter.save(guardian);

        ArgumentCaptor<GuardianEntity> captor = ArgumentCaptor.forClass(GuardianEntity.class);
        verify(guardianJpaRepository).save(captor.capture());
        GuardianEntity saved = captor.getValue();
        assertThat(saved.getId()).isEqualTo(id);
        assertThat(saved.getNom()).isEqualTo("Dupont");
        assertThat(saved.getPrenoms()).isEqualTo("Marie");
        assertThat(saved.getTelephone()).isEqualTo("0102");
        assertThat(saved.getEmail()).isEqualTo("m@ex.ml");
        assertThat(saved.isContactPrincipal()).isTrue();
    }

    @Test
    void findGuardian_mapsGuardianEntityToDomain() {
        UUID id = UUID.randomUUID();
        GuardianEntity entity = new GuardianEntity(id, "Dupont", "Marie", "0102", "m@ex.ml", true, null, null);
        when(guardianJpaRepository.findById(id)).thenReturn(Optional.of(entity));

        Optional<Guardian> result = adapter.findById(id);

        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(new Guardian(id, "Dupont", "Marie", "0102", "m@ex.ml", true));
    }

    @Test
    void saveLearner_syncsLearnerGuardianLinks() {
        UUID learnerId = UUID.randomUUID();
        UUID guardianId = UUID.randomUUID();
        Learner learner = new Learner(new LearnerId(learnerId), new Person(UUID.randomUUID(), "A", "B"), "MAT-1", true, Set.of(guardianId));

        adapter.save(learner);

        verify(learnerJpaRepository).save(any(LearnerEntity.class));
        verify(learnerGuardianJpaRepository).deleteByLearnerId(learnerId);
        ArgumentCaptor<List<LearnerGuardianEntity>> captor = ArgumentCaptor.forClass(List.class);
        verify(learnerGuardianJpaRepository).saveAll(captor.capture());
        assertThat(captor.getValue()).hasSize(1);
        assertThat(captor.getValue().get(0).getLearnerId()).isEqualTo(learnerId);
        assertThat(captor.getValue().get(0).getGuardianId()).isEqualTo(guardianId);
    }

    @Test
    void findGuardianByPersonRef_mapsEntity() {
        UUID id = UUID.randomUUID();
        UUID personRefId = UUID.randomUUID();
        GuardianEntity entity = new GuardianEntity(id, "Dupont", "Marie", "0102", "m@ex.ml", true, "ACCOUNT", personRefId);
        when(guardianJpaRepository.findByPersonRefTypeAndPersonRefId("ACCOUNT", personRefId)).thenReturn(Optional.of(entity));

        Optional<Guardian> result = adapter.findByPersonRefTypeAndPersonRefId("ACCOUNT", personRefId);

        assertThat(result).isPresent();
        assertThat(result.get().personRefType()).isEqualTo("ACCOUNT");
        assertThat(result.get().personRefId()).isEqualTo(personRefId);
    }

    @Test
    void saveGuardian_persistsPersonRef() {
        UUID id = UUID.randomUUID();
        UUID personRefId = UUID.randomUUID();
        Guardian guardian = new Guardian(id, "Dupont", "Marie", "0102", "m@ex.ml", true, "ACCOUNT", personRefId);

        adapter.save(guardian);

        ArgumentCaptor<GuardianEntity> captor = ArgumentCaptor.forClass(GuardianEntity.class);
        verify(guardianJpaRepository).save(captor.capture());
        assertThat(captor.getValue().getPersonRefType()).isEqualTo("ACCOUNT");
        assertThat(captor.getValue().getPersonRefId()).isEqualTo(personRefId);
    }

    @Test
    void findLearner_loadsResponsableIds() {
        UUID learnerId = UUID.randomUUID();
        UUID guardianId = UUID.randomUUID();
        LearnerEntity entity = new LearnerEntity(learnerId, UUID.randomUUID(), "MAT-1", true);
        when(learnerJpaRepository.findById(learnerId)).thenReturn(Optional.of(entity));
        when(learnerGuardianJpaRepository.findGuardianIdsByLearnerId(learnerId)).thenReturn(List.of(guardianId));

        Optional<Learner> result = adapter.findById(new LearnerId(learnerId));

        assertThat(result).isPresent();
        assertThat(result.get().responsableIds()).containsExactly(guardianId);
    }
}
