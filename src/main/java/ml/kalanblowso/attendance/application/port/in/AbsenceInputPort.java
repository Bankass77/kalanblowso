package ml.kalanblowso.attendance.application.port.in;

import ml.kalanblowso.attendance.application.port.output.AbsenceDeclarationOutputPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Transactional
@Service
public class AbsenceInputPort implements AbsenceUseCase {

    private final AbsenceDeclarationOutputPort outputPort;

    public AbsenceInputPort(AbsenceDeclarationOutputPort outputPort) {
        this.outputPort = outputPort;
    }

    @Override
    public List<AbsenceView> listerAbsences() {
        return outputPort.findAll();
    }

    @Override
    public List<AbsenceView> listerAbsencesPourApprenant(UUID learnerId) {
        return outputPort.findByLearnerId(learnerId);
    }

    @Override
    public void creerAbsence(CreerAbsenceCmd cmd) {
        outputPort.save(
                UUID.randomUUID(),
                UUID.fromString(cmd.learnerId()),
                UUID.fromString(cmd.enrollmentId()),
                cmd.status(),
                cmd.date()
        );
    }
}
