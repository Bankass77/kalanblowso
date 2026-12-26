package ml.kalanblowso.teaching.adapter.in.web;

import ml.kalanblowso.teaching.application.port.in.AssignTeacherUseCase;
import ml.kalanblowso.teaching.application.port.in.CreateTimetableUseCase;
import ml.kalanblowso.teaching.api.TeacherView;
import ml.kalanblowso.teaching.api.TeachingFacade;
import ml.kalanblowso.teaching.domain.vo.TeacherId;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/teaching")
public class TeachingController {

    private final AssignTeacherUseCase assignTeacherUseCase;
    private final CreateTimetableUseCase createTimetableUseCase;
    private final TeachingFacade teachingFacade;

    public TeachingController(AssignTeacherUseCase assignTeacherUseCase,
                              CreateTimetableUseCase createTimetableUseCase,
                              TeachingFacade teachingFacade) {
        this.assignTeacherUseCase = assignTeacherUseCase;
        this.createTimetableUseCase = createTimetableUseCase;
        this.teachingFacade = teachingFacade;
    }

    @GetMapping("/timetables")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Object> timetablesForClass(@RequestParam String className) {
        return ResponseEntity.ok().build();
    }

    @GetMapping("/teachers/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<TeacherView> getTeacher(@PathVariable TeacherId id) {
        Optional<TeacherView> view = teachingFacade.findTeacher(id);
        return view.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
