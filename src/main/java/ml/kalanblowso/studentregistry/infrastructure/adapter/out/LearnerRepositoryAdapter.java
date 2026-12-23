package ml.kalanblowso.studentregistry.infrastructure.adapter.out;

import ml.kalanblowso.studentregistry.application.port.output.GuardianRepository;
import ml.kalanblowso.studentregistry.application.port.output.LearnerRepository;
import ml.kalanblowso.studentregistry.domain.model.Guardian;
import ml.kalanblowso.studentregistry.domain.model.Learner;
import ml.kalanblowso.studentregistry.domain.vo.LearnerId;
import ml.kalanblowso.studentregistry.infrastructure.adapter.out.persistence.jpa.entity.LearnerEntity;
import ml.kalanblowso.studentregistry.infrastructure.adapter.out.persistence.jpa.entity.PersonEntity;
import ml.kalanblowso.studentregistry.infrastructure.adapter.out.persistence.jpa.repository.LearnerJpaRepository;
import ml.kalanblowso.studentregistry.infrastructure.adapter.out.persistence.jpa.repository.GuardianJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class LearnerRepositoryAdapter implements LearnerRepository, GuardianRepository {

    private final LearnerJpaRepository learnerJpaRepository;
    private final GuardianJpaRepository guardianJpaRepository;

    public LearnerRepositoryAdapter(LearnerJpaRepository learnerJpaRepository,
                                    GuardianJpaRepository guardianJpaRepository) {
        this.learnerJpaRepository = learnerJpaRepository;
        this.guardianJpaRepository = guardianJpaRepository;
    }

    @Override
    public Optional<Learner> findById(LearnerId id) {
        return learnerJpaRepository.findById(id.getId()).map(LearnerEntity::toDomaine);
    }

    @Override
    public boolean existsById(LearnerId id) {
        return learnerJpaRepository.existsById(id.getId());
    }

    @Override
    public Optional<Learner> findByMatricule(String matricule) {
        return learnerJpaRepository.findByMatricule(matricule).map(LearnerEntity::toDomaine);
    }

    @Override
    public void save(Learner learner) {
        learnerJpaRepository.save(new LearnerEntity(
                learner.id().getId(),
                learner.personne().id(),
                learner.matricule(),
                learner.statutActif()
        ));
    }

    @Override
    public Optional<Guardian> findById(UUID id) {
        return guardianJpaRepository.findById(id).map(p ->
                new Guardian(p.getId(), p.getNom(), p.getPrenoms(), null, null, false)
        );
    }

    @Override
    public void save(Guardian guardian) {
        guardianJpaRepository.save(new PersonEntity(
                guardian.id(), guardian.nom(), guardian.prenoms()
        ));
    }
}
