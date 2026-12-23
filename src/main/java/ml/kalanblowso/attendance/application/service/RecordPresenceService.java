package ml.kalanblowso.attendance.application.service;

import ml.kalanblowso.attendance.application.command.RecordPresenceCmd;
import ml.kalanblowso.attendance.application.port.in.RecordPresenceUseCase;
import ml.kalanblowso.attendance.application.port.output.AttendanceRecordRepository;
import ml.kalanblowso.attendance.domain.model.AttendanceRecord;
import ml.kalanblowso.attendance.domain.vo.AttendanceSessionId;

import java.util.UUID;

public class RecordPresenceService implements RecordPresenceUseCase {

    private final AttendanceRecordRepository recordRepository;

    public RecordPresenceService(AttendanceRecordRepository recordRepository) {
        this.recordRepository = recordRepository;
    }

    @Override
    public void record(RecordPresenceCmd cmd) {
        AttendanceRecord record = new AttendanceRecord(
                cmd.enrollmentId(),
                new AttendanceSessionId(cmd.sessionId()),
                cmd.status()
        );
        recordRepository.save(record);
    }
}
