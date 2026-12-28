package ml.kalanblowso.studentregistry.infrastructure.adapter.out;

import ml.kalanblowso.studentregistry.application.port.output.GuardianRepository;
import ml.kalanblowso.studentregistry.application.port.output.LearnerRepository;
import ml.kalanblowso.studentregistry.domain.model.Guardian;
import ml.kalanblowso.studentregistry.domain.model.Learner;
import ml.kalanblowso.studentregistry.domain.vo.LearnerId;
import ml.kalanblowso.studentregistry.infrastructure.adapter.out.persistence.jpa.entity.GuardianEntity;
import ml.kalanblowso.studentregistry.infrastructure.adapter.out.persistence.jpa.entity.LearnerEntity;
import ml.kalanblowso.studentregistry.infrastructure.adapter.out.persistence.jpa.entity.LearnerGuardianEntity;
import ml.kalanblowso.studentregistry.infrastructure.adapter.out.persistence.jpa.repository.GuardianJpaRepository;
import ml.kalanblowso.studentregistry.infrastructure.adapter.out.persistence.jpa.repository.LearnerGuardianJpaRepository;
import ml.kalanblowso.studentregistry.infrastructure.adapter.out.persistence.jpa.repository.LearnerJpaRepository;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class LearnerRepositoryAdapter implements LearnerRepository, GuardianRepository {

    private final LearnerJpaRepository learnerJpaRepository;
    private final GuardianJpaRepository guardianJpaRepository;
    private final LearnerGuardianJpaRepository learnerGuardianJpaRepository;

    public LearnerRepositoryAdapter(LearnerJpaRepository learnerJpaRepository,
                                    GuardianJpaRepository guardianJpaRepository,
                                    LearnerGuardianJpaRepository learnerGuardianJpaRepository) {
        this.learnerJpaRepository = learnerJpaRepository;
        this.guardianJpaRepository = guardianJpaRepository;
        this.learnerGuardianJpaRepository = learnerGuardianJpaRepository;
    }

    @Override
    public Optional<Learner> findById(LearnerId id) {
        return learnerJpaRepository.findById(id.getId()).map(this::toDomaine);
    }

    @Override
    public boolean existsById(LearnerId id) {
        return learnerJpaRepository.existsById(id.getId());
    }

    @Override
    public Optional<Learner> findByMatricule(String matricule) {
        return learnerJpaRepository.findByMatricule(matricule).map(this::toDomaine);
    }

    @Override
    public Optional<Learner> findByPersonId(UUID personId) {
        return learnerJpaRepository.findByPersonneId(personId).map(this::toDomaine);
    }

    @Override
    public List<Learner> findAllByIds(Collection<UUID> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return learnerJpaRepository.findAllById(ids).stream().map(this::toDomaine).toList();
    }

    @Override
    public List<Learner> findAllByGuardianId(UUID guardianId) {
        List<UUID> learnerIds = learnerGuardianJpaRepository.findLearnerIdsByGuardianId(guardianId);
        return findAllByIds(learnerIds);
    }

    @Override
    public List<Learner> findAll() {
        return learnerJpaRepository.findAll().stream().map(this::toDomaine).toList();
    }

    @Override
    public void save(Learner learner) {
        learnerJpaRepository.save(new LearnerEntity(
                learner.id().getId(),
                learner.personne().id(),
                learner.matricule(),
                learner.statutActif(),
                learner.sexe().name()
        ));
        syncGuardianLinks(learner.id().getId(), learner.responsableIds());
    }

    private void syncGuardianLinks(UUID learnerId, Set<UUID> responsableIds) {
        learnerGuardianJpaRepository.deleteByLearnerId(learnerId);
        if (responsableIds == null || responsableIds.isEmpty()) {
            return;
        }
        List<LearnerGuardianEntity> links = responsableIds.stream()
                .map(gid -> new LearnerGuardianEntity(learnerId, gid))
                .toList();
        learnerGuardianJpaRepository.saveAll(links);
    }

    private Learner toDomaine(LearnerEntity entity) {
        List<UUID> guardianIds = learnerGuardianJpaRepository.findGuardianIdsByLearnerId(entity.getId());
        return entity.toDomaine(new HashSet<>(guardianIds));
    }

    @Override
    public Optional<Guardian> findById(UUID id) {
        return guardianJpaRepository.findById(id).map(GuardianEntity::toDomaine);
    }

    @Override
    public Optional<Guardian> findByPersonRefTypeAndPersonRefId(String personRefType, UUID personRefId) {
        return guardianJpaRepository.findByPersonRefTypeAndPersonRefId(personRefType, personRefId)
                .map(GuardianEntity::toDomaine);
    }

    @Override
    public void save(Guardian guardian) {
        guardianJpaRepository.save(GuardianEntity.fromDomaine(guardian));
    }
}
