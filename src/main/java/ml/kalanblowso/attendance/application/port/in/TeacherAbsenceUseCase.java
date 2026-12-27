package ml.kalanblowso.attendance.application.port.in;

import java.util.List;
import java.util.UUID;

public interface TeacherAbsenceUseCase {
    List<TeacherAbsenceView> listerToutes();
    List<TeacherAbsenceView> listerPourEnseignant(UUID teacherId);
    List<TeacherAbsenceView> listerPourCompte(String accountId);
    void declarer(DeclareTeacherAbsenceCmd cmd);
    void declarerPourCompte(String accountId, DeclareTeacherAbsenceCmd cmd);
    void modifierStatut(UUID id, String status);
    void supprimer(UUID id);

    record TeacherAbsenceView(String id, String teacherId, String startDate, String endDate, String reason, String status) {}
    record DeclareTeacherAbsenceCmd(String teacherId, String startDate, String endDate, String reason) {}
}
