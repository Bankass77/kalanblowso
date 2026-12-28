package ml.kalanblowso.teaching.adapter.in.web;

import ml.kalanblowso.identityaccess.api.EstablishmentPerimeterApi;
import ml.kalanblowso.identityaccess.api.EstablishmentPerimeterNotFoundException;
import ml.kalanblowso.teaching.application.command.CreateTimetableCmd;
import ml.kalanblowso.teaching.application.command.MoveTimetableCmd;
import ml.kalanblowso.teaching.application.command.UpdateTimetableCmd;
import ml.kalanblowso.teaching.application.port.in.AssignTeacherUseCase;
import ml.kalanblowso.teaching.application.port.in.CreateTimetableUseCase;
import ml.kalanblowso.teaching.application.port.in.DuplicateTimetableUseCase;
import ml.kalanblowso.teaching.application.command.DuplicateTimetableCmd;
import ml.kalanblowso.teaching.application.service.DuplicateTimetableResult;
import ml.kalanblowso.teaching.application.port.input.GetClassScheduleUseCase;
import ml.kalanblowso.teaching.application.port.output.ClassScheduleContext;
import ml.kalanblowso.teaching.application.port.output.ClassScheduleContextPort;
import ml.kalanblowso.teaching.application.port.output.SubjectScheduleInfo;
import ml.kalanblowso.teaching.application.port.output.SubjectScheduleInfoPort;
import ml.kalanblowso.teaching.application.port.output.TeacherEligibilityPort;
import ml.kalanblowso.teaching.application.service.ManageTimetableService;
import ml.kalanblowso.teaching.api.TeacherView;
import ml.kalanblowso.teaching.api.TeachingFacade;
import ml.kalanblowso.teaching.api.TimetableSlotView;
import ml.kalanblowso.teaching.domain.model.Timetable;
import ml.kalanblowso.teaching.domain.vo.TeacherId;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class TeachingController {

    private final AssignTeacherUseCase assignTeacherUseCase;
    private final CreateTimetableUseCase createTimetableUseCase;
    private final TeachingFacade teachingFacade;
    private final ManageTimetableService manageTimetableService;
    private final GetClassScheduleUseCase getClassScheduleUseCase;
    private final DuplicateTimetableUseCase duplicateTimetableUseCase;
    private final EstablishmentPerimeterApi establishmentPerimeterApi;
    private final ClassScheduleContextPort classScheduleContextPort;
    private final SubjectScheduleInfoPort subjectScheduleInfoPort;
    private final TeacherEligibilityPort teacherEligibilityPort;

    public TeachingController(AssignTeacherUseCase assignTeacherUseCase,
                              CreateTimetableUseCase createTimetableUseCase,
                              TeachingFacade teachingFacade,
                              ManageTimetableService manageTimetableService,
                              GetClassScheduleUseCase getClassScheduleUseCase,
                              DuplicateTimetableUseCase duplicateTimetableUseCase,
                              EstablishmentPerimeterApi establishmentPerimeterApi,
                              ClassScheduleContextPort classScheduleContextPort,
                              SubjectScheduleInfoPort subjectScheduleInfoPort,
                              TeacherEligibilityPort teacherEligibilityPort) {
        this.assignTeacherUseCase = assignTeacherUseCase;
        this.createTimetableUseCase = createTimetableUseCase;
        this.teachingFacade = teachingFacade;
        this.manageTimetableService = manageTimetableService;
        this.getClassScheduleUseCase = getClassScheduleUseCase;
        this.duplicateTimetableUseCase = duplicateTimetableUseCase;
        this.establishmentPerimeterApi = establishmentPerimeterApi;
        this.classScheduleContextPort = classScheduleContextPort;
        this.subjectScheduleInfoPort = subjectScheduleInfoPort;
        this.teacherEligibilityPort = teacherEligibilityPort;
    }

    @GetMapping("/school-classes/{classId}/timetable")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<TimetableSlotView>> getClassSchedule(
            @PathVariable UUID classId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        assertClassPerimeter(classId);
        return ResponseEntity.ok(getClassScheduleUseCase.getClassSchedule(classId, from, to));
    }

    @PostMapping("/school-classes/{classId}/timetable")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UUID> createTimetable(@PathVariable UUID classId, @RequestBody CreateTimetableCmd cmd) {
        ClassScheduleContext ctx = assertClassPerimeter(classId);
        assertSubjectPerimeter(ctx, cmd.subjectId());
        assertTeacherPerimeter(ctx, cmd.teacherId());
        // POST ignore tout identifiant fourni par le client
        CreateTimetableCmd toCreate = new CreateTimetableCmd(UUID.randomUUID(), classId, cmd.dayDate(), cmd.startTime(), cmd.endTime(), cmd.subjectId(), cmd.subjectLabel(), cmd.teacherId(), cmd.roomId(), cmd.period(), cmd.status(), cmd.movedNote(), null);
        try {
            UUID id = createTimetableUseCase.create(toCreate);
            return ResponseEntity.status(HttpStatus.CREATED).body(id);
        } catch (IllegalArgumentException e) {
            if (isNotFoundMessage(e)) return ResponseEntity.notFound().build();
            return ResponseEntity.badRequest().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @PutMapping("/timetables/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> updateTimetable(@PathVariable UUID id, @RequestBody UpdateTimetableCmd cmd) {
        Timetable existing = getExistingOr404(id);
        assertClassPerimeter(existing.classId());
        ClassScheduleContext targetCtx = assertClassPerimeter(cmd.classId());
        assertSubjectPerimeter(targetCtx, cmd.subjectId());
        assertTeacherPerimeter(targetCtx, cmd.teacherId());
        UpdateTimetableCmd toUpdate = new UpdateTimetableCmd(id, cmd.classId(), cmd.dayDate(), cmd.startTime(), cmd.endTime(), cmd.subjectId(), cmd.subjectLabel(), cmd.teacherId(), cmd.roomId(), cmd.period());
        try {
            manageTimetableService.update(toUpdate);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            if (isNotFoundMessage(e)) return ResponseEntity.notFound().build();
            return ResponseEntity.badRequest().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @DeleteMapping("/timetables/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteTimetable(@PathVariable UUID id) {
        Timetable existing = getExistingOr404(id);
        assertClassPerimeter(existing.classId());
        try {
            manageTimetableService.delete(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            if (isNotFoundMessage(e)) return ResponseEntity.notFound().build();
            return ResponseEntity.badRequest().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @PostMapping("/timetables/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> cancelTimetable(@PathVariable UUID id) {
        Timetable existing = getExistingOr404(id);
        assertClassPerimeter(existing.classId());
        manageTimetableService.cancel(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/timetables/{id}/reactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> reactivateTimetable(@PathVariable UUID id) {
        Timetable existing = getExistingOr404(id);
        assertClassPerimeter(existing.classId());
        try {
            manageTimetableService.reactivate(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            if (isNotFoundMessage(e)) return ResponseEntity.notFound().build();
            return ResponseEntity.badRequest().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @PostMapping("/timetables/{id}/move")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> moveTimetable(@PathVariable UUID id, @RequestBody MoveTimetableCmd cmd) {
        Timetable existing = getExistingOr404(id);
        assertClassPerimeter(existing.classId());
        // POST ignore tout identifiant fourni par le client pour la cible
        MoveTimetableCmd toMove = new MoveTimetableCmd(id, null, cmd.newDayDate(), cmd.newStartTime(), cmd.newEndTime(), cmd.newRoomId(), cmd.newPeriod(), cmd.movedNote());
        try {
            manageTimetableService.move(toMove);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            if (isNotFoundMessage(e)) return ResponseEntity.notFound().build();
            return ResponseEntity.badRequest().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @PostMapping("/school-classes/{classId}/timetable/duplicate/preview")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> previewDuplicate(@PathVariable UUID classId, @RequestBody DuplicateTimetableRequest body) {
        assertClassPerimeter(classId);
        try {
            DuplicateTimetableResult result = duplicateTimetableUseCase.preview(
                    new DuplicateTimetableCmd(classId, body.sourceWeekStart(), body.targetStart(), body.targetEnd(), body.excludedWeekStarts()));
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage()));
        }
    }

    @PostMapping("/school-classes/{classId}/timetable/duplicate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> duplicate(@PathVariable UUID classId, @RequestBody DuplicateTimetableRequest body) {
        assertClassPerimeter(classId);
        try {
            DuplicateTimetableResult result = duplicateTimetableUseCase.execute(
                    new DuplicateTimetableCmd(classId, body.sourceWeekStart(), body.targetStart(), body.targetEnd(), body.excludedWeekStarts()));
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage()));
        }
    }

    public record DuplicateTimetableRequest(java.time.LocalDate sourceWeekStart, java.time.LocalDate targetStart, java.time.LocalDate targetEnd, java.util.List<java.time.LocalDate> excludedWeekStarts) {}

    @GetMapping("/teaching/teachers/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<TeacherView> getTeacher(@PathVariable TeacherId id) {
        Optional<TeacherView> view = teachingFacade.findTeacher(id);
        return view.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @ExceptionHandler(EstablishmentPerimeterNotFoundException.class)
    public ResponseEntity<ProblemDetail> handlePerimeterNotFound(EstablishmentPerimeterNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Ressource introuvable"));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> handleAccessDenied(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, "Accès refusé"));
    }

    private Timetable getExistingOr404(UUID id) {
        try {
            return manageTimetableService.getById(id);
        } catch (IllegalArgumentException e) {
            throw new TimetableNotFoundException(id);
        }
    }

    @ExceptionHandler(TimetableNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleNotFound(TimetableNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Ressource introuvable"));
    }

    private ClassScheduleContext assertClassPerimeter(UUID classId) {
        if (classId == null) {
            throw new AccessDeniedException("Établissement non résolu");
        }
        ClassScheduleContext ctx = classScheduleContextPort.findByClassId(classId)
                .orElseThrow(() -> new EstablishmentPerimeterNotFoundException("Classe introuvable"));
        UUID accountId = currentAccountId();
        establishmentPerimeterApi.assertCanAccess(accountId, String.valueOf(ctx.establishmentId()));
        return ctx;
    }

    private void assertSubjectPerimeter(ClassScheduleContext classCtx, UUID subjectId) {
        if (subjectId == null) return;
        SubjectScheduleInfo subject = subjectScheduleInfoPort.findById(subjectId)
                .orElseThrow(() -> new EstablishmentPerimeterNotFoundException("Matière introuvable"));
        if (!classCtx.establishmentId().equals(subject.establishmentId())) {
            throw new EstablishmentPerimeterNotFoundException("Matière hors périmètre");
        }
    }

    private void assertTeacherPerimeter(ClassScheduleContext classCtx, UUID teacherId) {
        if (teacherId == null) return;
        // Enseignant hors périmètre établissement => 404 (spec §3)
        if (!teacherEligibilityPort.isActiveTeacherInEstablishment(teacherId, classCtx.establishmentId())) {
            throw new EstablishmentPerimeterNotFoundException("Enseignant hors périmètre");
        }
    }


    private boolean isNotFoundMessage(IllegalArgumentException e) {
        return e.getMessage() != null && e.getMessage().toLowerCase().contains("introuvable");
    }

    private UUID currentAccountId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null) {
            throw new AccessDeniedException("Non authentifié");
        }
        Object principal = auth.getPrincipal();
        if (principal instanceof UserDetails ud) {
            try { return UUID.fromString(ud.getUsername()); } catch (Exception e) { throw new AccessDeniedException("Sujet invalide"); }
        }
        try {
            java.lang.reflect.Method m = principal.getClass().getMethod("getId");
            Object id = m.invoke(principal);
            if (id instanceof UUID uuid) return uuid;
        } catch (Exception ignored) { }
        String raw = principal.toString();
        try { return UUID.fromString(raw); } catch (Exception e) { throw new AccessDeniedException("Sujet invalide"); }
    }

    static class TimetableNotFoundException extends RuntimeException {
        TimetableNotFoundException(UUID id) { super("Créneau introuvable: " + id); }
    }
}
