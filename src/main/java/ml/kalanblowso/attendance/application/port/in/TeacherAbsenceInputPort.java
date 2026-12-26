package ml.kalanblowso.attendance.application.port.in;

import ml.kalanblowso.attendance.application.port.output.TeacherAbsenceOutputPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Transactional
@Service
public class TeacherAbsenceInputPort implements TeacherAbsenceUseCase {

    private final TeacherAbsenceOutputPort outputPort;

    public TeacherAbsenceInputPort(TeacherAbsenceOutputPort outputPort) {
        this.outputPort = outputPort;
    }

    @Override
    public List<TeacherAbsenceView> listerToutes() {
        return outputPort.findAll();
    }

    @Override
    public List<TeacherAbsenceView> listerPourEnseignant(UUID teacherId) {
        return outputPort.findByTeacherId(teacherId);
    }

    @Override
    public List<TeacherAbsenceView> listerPourCompte(String accountId) {
        return outputPort.findByAccountId(accountId);
    }

    @Override
    public void declarer(DeclareTeacherAbsenceCmd cmd) {
        outputPort.save(UUID.randomUUID(), UUID.fromString(cmd.teacherId()), null, cmd.startDate(), cmd.endDate(), cmd.reason(), "DECLAREE");
    }

    @Override
    public void declarerPourCompte(String accountId, DeclareTeacherAbsenceCmd cmd) {
        outputPort.save(UUID.randomUUID(), UUID.fromString(cmd.teacherId()), accountId, cmd.startDate(), cmd.endDate(), cmd.reason(), "DECLAREE");
    }

    @Override
    public void modifierStatut(UUID id, String status) {
        outputPort.updateStatus(id, status);
    }

    @Override
    public void supprimer(UUID id) {
        outputPort.deleteById(id);
    }
}
