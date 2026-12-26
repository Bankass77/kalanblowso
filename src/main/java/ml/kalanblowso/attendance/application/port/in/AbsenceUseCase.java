package ml.kalanblowso.attendance.application.port.in;

import java.util.List;
import java.util.UUID;

public interface AbsenceUseCase {
    List<AbsenceView> listerAbsences();

    List<AbsenceView> listerAbsencesPourApprenant(UUID learnerId);

    void creerAbsence(CreerAbsenceCmd cmd);

    record AbsenceView(String id, String enrollmentId, String learnerId, String status, String date) {}

    record CreerAbsenceCmd(String enrollmentId, String learnerId, String status, String date) {}
}
