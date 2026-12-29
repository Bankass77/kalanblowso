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
    /**
     * Résout l'apprenant lié à une personne (personRef) pour le lien élève self.
     * Utilisé par AccountAccessGuard pour vérifier qu'un compte élève accède à ses propres données.
     *
     * @param personId identifiant de la personne (personRef.id)
     * @return l'apprenant lié à cette personne, vide si aucun
     */
    Optional<Learner> findByPersonId(UUID personId);
    List<Learner> findAllByIds(Collection<UUID> ids);
    List<Learner> findAllByGuardianId(UUID guardianId);
    List<Learner> findAll();
    void save(Learner learner);
}
