package ml.kalanblowso.attendance.application.port.output;

import ml.kalanblowso.attendance.application.port.in.TeacherAbsenceUseCase;

import java.util.List;
import java.util.UUID;

public interface TeacherAbsenceOutputPort {
    List<TeacherAbsenceUseCase.TeacherAbsenceView> findAll();
    List<TeacherAbsenceUseCase.TeacherAbsenceView> findByTeacherId(UUID teacherId);
    List<TeacherAbsenceUseCase.TeacherAbsenceView> findByAccountId(String accountId);
    void save(UUID id, UUID teacherId, String accountId, String startDate, String endDate, String reason, String status);
    void updateStatus(UUID id, String status);
    void deleteById(UUID id);
}
