package ml.kalanblowso.studentregistry.application.port.output;

import ml.kalanblowso.studentregistry.domain.model.Learner;
import ml.kalanblowso.studentregistry.domain.vo.LearnerId;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LearnerRepository {
    Optional<Learner> findById(LearnerId id);
    boolean existsById(LearnerId id);
    Optional<Learner> findByMatricule(String matricule);
    Optional<Learner> findByPersonId(UUID personId);
    List<Learner> findAllByIds(Collection<UUID> ids);
    List<Learner> findAllByGuardianId(UUID guardianId);
    List<Learner> findAll();
    void save(Learner learner);
}
