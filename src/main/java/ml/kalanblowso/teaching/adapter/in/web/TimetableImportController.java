package ml.kalanblowso.teaching.adapter.in.web;

import ml.kalanblowso.teaching.application.service.TimetableImportService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/timetables/import")
public class TimetableImportController {

    private final TimetableImportService importService;

    public TimetableImportController(TimetableImportService importService) {
        this.importService = importService;
    }

    /**
     * Prévisualisation import CSV (A6 gabarit provisoire). Aucune donnée enregistrée.
     * Colonnes: classId,dayDate,startTime,endTime,subjectId,teacherId,roomId,period
     */
    @PostMapping(value = "/preview", consumes = {MediaType.TEXT_PLAIN_VALUE, "text/csv", MediaType.APPLICATION_JSON_VALUE})
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TimetableImportService.ImportReport> preview(@RequestBody String csv) {
        return ResponseEntity.ok(importService.preview(csv));
    }

    @GetMapping("/template")
    @PreAuthorize("hasRole('ADMIN') or hasRole('VIE_SCOLAIRE')")
    public ResponseEntity<Map<String, String>> template() {
        return ResponseEntity.ok(Map.of(
                "format", "CSV (gabarit provisoire A6 - à valider)",
                "columns", "classId,dayDate,startTime,endTime,subjectId,teacherId,roomId,period",
                "example", "11111111-1111-1111-1111-111111111111,2026-10-01,08:00,09:00,33333333-3333-3333-3333-333333333333,22222222-2222-2222-2222-222222222222,SALLE-1,2026-2027"
        ));
    }
}
