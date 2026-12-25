package ml.kalanblowso.attendance.application.service;

import org.springframework.stereotype.Service;

import ml.kalanblowso.attendance.application.command.JustifyAbsenceCmd;
import ml.kalanblowso.attendance.application.port.in.JustifyAbsenceUseCase;
import ml.kalanblowso.attendance.application.port.output.AttendanceRecordRepository;

@Service
public class JustifyAbsenceService implements JustifyAbsenceUseCase {

    private final AttendanceRecordRepository recordRepository;

    public JustifyAbsenceService(AttendanceRecordRepository recordRepository) {
        this.recordRepository = recordRepository;
    }

    @Override
    public void justify(JustifyAbsenceCmd cmd) {
        recordRepository.findById(cmd.attendanceRecordId()).ifPresent(recordRepository::save
        );
    }
}
