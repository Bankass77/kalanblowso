package ml.kalanblowso.studentregistry.application.port.output;

import ml.kalanblowso.studentregistry.domain.model.Learner;
import ml.kalanblowso.studentregistry.domain.vo.LearnerId;

import java.util.Optional;

public interface LearnerRepository {
    Optional<Learner> findById(LearnerId id);
    boolean existsById(LearnerId id);
    Optional<Learner> findByMatricule(String matricule);
    void save(Learner learner);
}
