package ml.kalanblowso.attendance.adapter.in.web;

import ml.kalanblowso.attendance.application.command.RecordPresenceCmd;
import ml.kalanblowso.attendance.application.port.in.JustifyAbsenceUseCase;
import ml.kalanblowso.attendance.application.port.in.RecordPresenceUseCase;
import ml.kalanblowso.attendance.api.AttendanceFacade;
import ml.kalanblowso.attendance.api.AttendanceRecordView;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/attendance-records")
public class AttendanceController {

    private final RecordPresenceUseCase recordPresenceUseCase;
    private final JustifyAbsenceUseCase justifyAbsenceUseCase;
    private final AttendanceFacade attendanceFacade;

    public AttendanceController(RecordPresenceUseCase recordPresenceUseCase,
                                JustifyAbsenceUseCase justifyAbsenceUseCase,
                                AttendanceFacade attendanceFacade) {
        this.recordPresenceUseCase = recordPresenceUseCase;
        this.justifyAbsenceUseCase = justifyAbsenceUseCase;
        this.attendanceFacade = attendanceFacade;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('ENSEIGNANT')")
    public ResponseEntity<Object> recordPresence(@RequestParam UUID enrollmentId,
                                            @RequestParam String status) {
        recordPresenceUseCase.recordPresence(new RecordPresenceCmd(
                enrollmentId, UUID.randomUUID(), status
        ));
        return ResponseEntity.ok().build();
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<AttendanceRecordView>> findAttendance(
            @RequestParam("session") String sessionId) {
        return ResponseEntity.ok(List.of());
    }
}
