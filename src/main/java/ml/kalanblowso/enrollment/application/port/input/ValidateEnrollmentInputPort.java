package ml.kalanblowso.enrollment.application.port.input;

import ml.kalanblowso.enrollment.application.port.output.EnrollmentRepository;
import ml.kalanblowso.enrollment.application.port.output.SchoolYearPort;
import ml.kalanblowso.enrollment.application.port.output.StudentRegistryPort;
import ml.kalanblowso.enrollment.application.usecases.ValidateEnrollmentUseCase;
import ml.kalanblowso.enrollment.domain.model.Enrollment;
import ml.kalanblowso.enrollment.domain.vo.EnrollmentId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ValidateEnrollmentInputPort implements ValidateEnrollmentUseCase {

    private final EnrollmentRepository repository;
    private final SchoolYearPort schoolYearPort;
    private final StudentRegistryPort studentRegistryPort;

    public ValidateEnrollmentInputPort(EnrollmentRepository repository,
                                       SchoolYearPort schoolYearPort,
                                       StudentRegistryPort studentRegistryPort) {
        this.repository = repository;
        this.schoolYearPort = schoolYearPort;
        this.studentRegistryPort = studentRegistryPort;
    }

    @Override
    public void valider(EnrollmentId id) {
        Enrollment inscription = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Inscription introuvable : " + id));
        if (!studentRegistryPort.learnerExiste(inscription.learnerId())) {
            throw new IllegalArgumentException("L'apprenant est introuvable");
        }
        if (schoolYearPort.estCloturee(inscription.schoolYearId())) {
            throw new IllegalArgumentException("Impossible de valider : l'annee scolaire est fermee");
        }
        Enrollment validee = inscription.valider();
        if (validee.statut() == ml.kalanblowso.enrollment.domain.model.EnrollmentStatus.ACTIVE && inscription.statut() != validee.statut()) {
            Enrollment.verifierPasDeDoublon(repository.findActiveByLearnerAndYear(inscription.learnerId(), inscription.schoolYearId()), validee);
        }
        repository.save(validee);
    }

    @Override
    public void annuler(EnrollmentId id) {
        Enrollment inscription = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Inscription introuvable : " + id));
        if (schoolYearPort.estCloturee(inscription.schoolYearId())) {
            throw new IllegalArgumentException("Impossible d'annuler : l'annee scolaire est fermee");
        }
        repository.save(inscription.annuler());
    }
}
