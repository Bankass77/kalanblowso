package ml.kalanblowso.attendance.infrastructure.adapter.out;

import ml.kalanblowso.attendance.application.port.output.AttendanceRecordRepository;
import ml.kalanblowso.attendance.application.port.output.AttendanceSessionRepository;
import ml.kalanblowso.attendance.domain.model.AttendanceRecord;
import ml.kalanblowso.attendance.domain.model.AttendanceSession;
import ml.kalanblowso.attendance.domain.vo.AttendanceSessionId;
import ml.kalanblowso.attendance.infrastructure.adapter.out.persistence.jpa.entity.AttendanceRecordJpaEntity;
import ml.kalanblowso.attendance.infrastructure.adapter.out.persistence.jpa.entity.AttendanceSessionJpaEntity;
import ml.kalanblowso.attendance.infrastructure.adapter.out.persistence.jpa.repository.AbsenceJustificationJpaRepository;
import ml.kalanblowso.attendance.infrastructure.adapter.out.persistence.jpa.repository.AttendanceRecordJpaRepository;
import ml.kalanblowso.attendance.infrastructure.adapter.out.persistence.jpa.repository.AttendanceSessionJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class AttendanceSessionRepositoryAdapter implements AttendanceSessionRepository, AttendanceRecordRepository {

    private final AttendanceSessionJpaRepository sessionJpaRepository;
    private final AttendanceRecordJpaRepository recordJpaRepository;
    private final AbsenceJustificationJpaRepository justificationJpaRepository;

    public AttendanceSessionRepositoryAdapter(AttendanceSessionJpaRepository sessionJpaRepository,
                                              AttendanceRecordJpaRepository recordJpaRepository,
                                              AbsenceJustificationJpaRepository justificationJpaRepository) {
        this.sessionJpaRepository = sessionJpaRepository;
        this.recordJpaRepository = recordJpaRepository;
        this.justificationJpaRepository = justificationJpaRepository;
    }

    @Override
    public Optional<AttendanceSession> findById(AttendanceSessionId id) {
        return sessionJpaRepository.findById(id.getId()).map(AttendanceSessionJpaEntity::toDomaine);
    }

    @Override
    public boolean existsById(AttendanceSessionId id) {
        return sessionJpaRepository.existsById(id.getId());
    }

    @Override
    public void save(AttendanceSession session) {
        sessionJpaRepository.save(new AttendanceSessionJpaEntity(
                session.id().getId(),
                session.classId(),
                session.period()
        ));
    }

    @Override
    public Optional<AttendanceRecord> findById(UUID id) {
        return recordJpaRepository.findById(id).map(AttendanceRecordJpaEntity::toDomaine);
    }

    @Override
    public java.util.List<AttendanceRecord> findBySessionId(AttendanceSessionId sessionId) {
        return recordJpaRepository.findBySessionId(sessionId.getId()).stream()
                .map(AttendanceRecordJpaEntity::toDomaine)
                .toList();
    }

    @Override
    public void save(AttendanceRecord attendanceRecord) {
        recordJpaRepository.save(new AttendanceRecordJpaEntity(
                UUID.randomUUID(),
                attendanceRecord.enrollmentId(),
                attendanceRecord.sessionId().getId(),
                attendanceRecord.status()
        ));
    }
}
