package ml.kalanblowso.studentregistry.application.port.input;

import ml.kalanblowso.studentregistry.application.command.CreateLearnerCmd;
import ml.kalanblowso.studentregistry.application.command.LinkGuardianCmd;
import ml.kalanblowso.studentregistry.application.port.output.GuardianRepository;
import ml.kalanblowso.studentregistry.application.port.output.LearnerRepository;
import ml.kalanblowso.studentregistry.application.usecases.StudentRegistryUseCase;
import ml.kalanblowso.studentregistry.domain.model.Guardian;
import ml.kalanblowso.studentregistry.domain.model.Learner;
import ml.kalanblowso.studentregistry.domain.model.LearnerIntrouvableException;
import ml.kalanblowso.studentregistry.domain.model.Person;
import ml.kalanblowso.studentregistry.domain.vo.LearnerId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Transactional
@Service
public class StudentRegistryInputPort implements StudentRegistryUseCase, ml.kalanblowso.studentregistry.api.StudentRegistryFacade {

    private final LearnerRepository learnerRepository;
    private final GuardianRepository guardianRepository;

    public StudentRegistryInputPort(LearnerRepository learnerRepository,
                                    GuardianRepository guardianRepository) {
        this.learnerRepository = learnerRepository;
        this.guardianRepository = guardianRepository;
    }

    @Override
    public LearnerId creerLearner(CreateLearnerCmd cmd) {
        Learner learner = new Learner(
                new LearnerId(UUID.randomUUID()),
                new Person(
                        cmd.personneId(), "", ""
                ),
                cmd.matricule(),
                cmd.statutActif()
        );
        learnerRepository.save(learner);
        return learner.id();
    }

    @Override
    public void associerResponsable(LinkGuardianCmd cmd) {
        Learner learner = learnerRepository.findById(cmd.learnerId())
                .orElseThrow(() -> new LearnerIntrouvableException(cmd.learnerId()));
        Guardian guardian = guardianRepository.findById(cmd.guardianId())
                .orElseGet(() -> {
                    Guardian nouveau = new Guardian(
                            cmd.guardianId(), cmd.nom(), cmd.prenoms(),
                            cmd.telephone(), cmd.email(), cmd.contactPrincipal()
                    );
                    guardianRepository.save(nouveau);
                    return nouveau;
                });
        learnerRepository.save(learner.ajouterResponsable(guardian.id()));
    }

    @Override
    public List<ml.kalanblowso.studentregistry.api.LearnerView> findLearnersForGuardian(String type, UUID id) {
        return guardianRepository.findByPersonRefTypeAndPersonRefId(type, id)
                .map(g -> learnerRepository.findAllByGuardianId(g.id()).stream()
                        .map(l -> new ml.kalanblowso.studentregistry.api.LearnerView(l.id().getId(), l.matricule(), l.statutActif()))
                        .toList())
                .orElseGet(List::of);
    }

    @Override
    public java.util.Optional<ml.kalanblowso.studentregistry.api.LearnerView> findLearnerByPersonRef(String type, UUID id) {
        // Lien ELEVE (self) : le personRef du compte pointe vers la personne du learner.
        return learnerRepository.findByPersonId(id)
                .map(l -> new ml.kalanblowso.studentregistry.api.LearnerView(l.id().getId(), l.matricule(), l.statutActif()));
    }
}
