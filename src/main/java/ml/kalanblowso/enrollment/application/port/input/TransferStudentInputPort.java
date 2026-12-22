package ml.kalanblowso.enrollment.application.port.input;

import ml.kalanblowso.enrollment.application.command.TransferStudentCmd;
import ml.kalanblowso.enrollment.application.port.output.EnrollmentRepository;
import ml.kalanblowso.enrollment.application.usecases.TransferStudentUseCase;
import ml.kalanblowso.enrollment.domain.model.Enrollment;
import ml.kalanblowso.enrollment.domain.model.EnrollmentStatus;
import ml.kalanblowso.enrollment.domain.model.Transfer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

@Service
@Transactional
public class TransferStudentInputPort implements TransferStudentUseCase {

    private final EnrollmentRepository repository;

    public TransferStudentInputPort(EnrollmentRepository repository) {
        this.repository = repository;
    }

    @Override
    public void transferer(TransferStudentCmd cmd) {
        Enrollment inscription = repository.findById(cmd.enrollmentId())
                .orElseThrow(() -> new IllegalArgumentException("Inscription introuvable : " + cmd.enrollmentId()));

        // Creation du domaine de transfert (tracabilite)
        new Transfer(
                UUID.randomUUID(),
                inscription.id().getId(),
                cmd.etablissementOrigineId(),
                cmd.etablissementDestinationId(),
                LocalDate.now(ZoneId.systemDefault()),
                cmd.motif()
        );

        // Passage de l'inscription en statut transfere
        Enrollment transferee = new Enrollment(
                inscription.id(), inscription.learnerId(), inscription.schoolYearId(),
                EnrollmentStatus.TRANSFERRED, inscription.dateInscription()
        );
        repository.save(transferee);
    }
}
