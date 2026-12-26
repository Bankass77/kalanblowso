package ml.kalanblowso.enrollment.application.port.input;

import ml.kalanblowso.enrollment.application.command.CreateEnrollmentCmd;
import ml.kalanblowso.enrollment.application.port.output.AcademicStructurePort;
import ml.kalanblowso.enrollment.application.port.output.EnrollmentRepository;
import ml.kalanblowso.enrollment.application.port.output.SchoolYearPort;
import ml.kalanblowso.enrollment.application.port.output.StudentRegistryPort;
import ml.kalanblowso.enrollment.application.usecases.InscriptionUseCase;
import ml.kalanblowso.enrollment.domain.model.Enrollment;
import ml.kalanblowso.enrollment.domain.model.EnrollmentStatus;
import ml.kalanblowso.enrollment.domain.vo.EnrollmentId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class InscriptionInputPort implements InscriptionUseCase {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRegistryPort studentRegistryPort;
    private final SchoolYearPort schoolYearPort;
    private final AcademicStructurePort academicStructurePort;

    public InscriptionInputPort(EnrollmentRepository enrollmentRepository,
                                StudentRegistryPort studentRegistryPort,
                                SchoolYearPort schoolYearPort,
                                AcademicStructurePort academicStructurePort) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentRegistryPort = studentRegistryPort;
        this.schoolYearPort = schoolYearPort;
        this.academicStructurePort = academicStructurePort;
    }

    @Override
    public EnrollmentId inscrire(CreateEnrollmentCmd cmd) {
        if (!studentRegistryPort.learnerExiste(cmd.learnerId())) {
            throw new IllegalArgumentException("L'apprenant est introuvable");
        }
        if (!schoolYearPort.schoolYearExiste(cmd.schoolYearId())) {
            throw new IllegalArgumentException("L'annee scolaire est introuvable");
        }

        List<Enrollment> existantes = enrollmentRepository.findActiveByLearnerAndYear(
                cmd.learnerId(), cmd.schoolYearId());
        Enrollment candidat = new Enrollment(
                new EnrollmentId(UUID.randomUUID()), cmd.learnerId(), cmd.schoolYearId(),
                EnrollmentStatus.ACTIVE, LocalDate.now(ZoneId.systemDefault())
        );
        Enrollment.verifierPasDeDoublon(existantes, candidat);

        enrollmentRepository.save(candidat);
        return candidat.id();
    }

    @Override
    public EnrollmentId creerDossier(CreateEnrollmentCmd cmd) {
        if (!studentRegistryPort.learnerExiste(cmd.learnerId())) {
            throw new IllegalArgumentException("L'apprenant est introuvable");
        }
        if (!schoolYearPort.schoolYearExiste(cmd.schoolYearId())) {
            throw new IllegalArgumentException("L'annee scolaire est introuvable");
        }
        Enrollment candidat = new Enrollment(
                new EnrollmentId(UUID.randomUUID()), cmd.learnerId(), cmd.schoolYearId(),
                EnrollmentStatus.PENDING, LocalDate.now(ZoneId.systemDefault())
        );
        enrollmentRepository.save(candidat);
        return candidat.id();
    }
}
