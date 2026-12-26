package ml.kalanblowso.attendance.application.port.in;

import java.util.List;

public interface AbsenceUseCase {
    List<AbsenceView> listerAbsences();

    void creerAbsence(CreerAbsenceCmd cmd);

    record AbsenceView(String id, String enrollmentId, String status, String date) {}

    record CreerAbsenceCmd(String enrollmentId, String status, String date) {}
}
