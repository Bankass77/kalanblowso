package ml.kalanblowso.attendance.application.port.output;

import ml.kalanblowso.attendance.application.port.in.AbsenceUseCase;

import java.util.List;
import java.util.UUID;

public interface AbsenceDeclarationOutputPort {
    List<AbsenceUseCase.AbsenceView> findAll();
    List<AbsenceUseCase.AbsenceView> findByLearnerId(UUID learnerId);
    void save(UUID id, UUID learnerId, UUID enrollmentId, String status, String date);
}
