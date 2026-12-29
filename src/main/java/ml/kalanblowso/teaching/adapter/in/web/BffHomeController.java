package ml.kalanblowso.teaching.adapter.in.web;

import jakarta.servlet.http.HttpServletRequest;
import ml.kalanblowso.academicstructure.api.AcademicStructureFacade;
import ml.kalanblowso.academicstructure.api.CurrentAccountIdResolver;
import ml.kalanblowso.academicstructure.api.SchoolClassView;
import ml.kalanblowso.attendance.api.AttendanceFacade;
import ml.kalanblowso.enrollment.api.EnrollmentFacade;
import ml.kalanblowso.identityaccess.api.AccountAccessGuard;
import ml.kalanblowso.identityaccess.api.EstablishmentPerimeterApi;
import ml.kalanblowso.identityaccess.api.EstablishmentPerimeterNotFoundException;
import ml.kalanblowso.schoolyear.api.SchoolYearFacade;
import ml.kalanblowso.schoolyear.api.SchoolYearView;
import ml.kalanblowso.teaching.api.TeachingFacade;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/bff/home")
public class BffHomeController {

    private final AccountAccessGuard accountAccessGuard;
    private final EnrollmentFacade enrollmentFacade;
    private final TeachingFacade teachingFacade;
    private final AttendanceFacade attendanceFacade;
    private final AcademicStructureFacade academicStructureFacade;
    private final SchoolYearFacade schoolYearFacade;
    private final EstablishmentPerimeterApi establishmentPerimeterApi;
    private final CurrentAccountIdResolver accountIdResolver;

    public BffHomeController(AccountAccessGuard accountAccessGuard,
                             EnrollmentFacade enrollmentFacade,
                             TeachingFacade teachingFacade,
                             AttendanceFacade attendanceFacade,
                             AcademicStructureFacade academicStructureFacade,
                             SchoolYearFacade schoolYearFacade,
                             EstablishmentPerimeterApi establishmentPerimeterApi,
                             CurrentAccountIdResolver accountIdResolver) {
        this.accountAccessGuard = accountAccessGuard;
        this.enrollmentFacade = enrollmentFacade;
        this.teachingFacade = teachingFacade;
        this.attendanceFacade = attendanceFacade;
        this.academicStructureFacade = academicStructureFacade;
        this.schoolYearFacade = schoolYearFacade;
        this.establishmentPerimeterApi = establishmentPerimeterApi;
        this.accountIdResolver = accountIdResolver;
    }

    @GetMapping("/timetable")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> timetable(@RequestParam UUID learnerId,
                                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                       HttpServletRequest request) {
        String subject = BffSubjectResolver.resolve(request)
                .orElse(null);
        if (subject == null) {
            return ResponseEntity.status(401).body(Map.of("authenticated", false));
        }
        try {
            accountAccessGuard.assertCanReadLearner(subject, learnerId);
        } catch (EstablishmentPerimeterNotFoundException e) {
            return ResponseEntity.status(404).body(Map.of("error", "not_found"));
        } catch (SecurityException e) {
            String msg = e.getMessage() == null ? "" : e.getMessage();
            if (msg.startsWith("Sujet invalide") || msg.startsWith("Compte introuvable")) {
                return ResponseEntity.status(401).body(Map.of("authenticated", false));
            }
            return ResponseEntity.status(403).body(Map.of("error", "forbidden"));
        }
        return enrollmentFacade.findCurrentClassIdForLearner(learnerId)
                .map(classId -> ResponseEntity.ok(teachingFacade.getDaySchedule(classId, date)))
                .orElseGet(() -> ResponseEntity.ok(List.of()));
    }

    @GetMapping("/absences")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> absences(@RequestParam UUID learnerId, HttpServletRequest request) {
        String subject = BffSubjectResolver.resolve(request)
                .orElse(null);
        if (subject == null) {
            return ResponseEntity.status(401).body(Map.of("authenticated", false));
        }
        try {
            accountAccessGuard.assertCanReadLearner(subject, learnerId);
        } catch (EstablishmentPerimeterNotFoundException e) {
            return ResponseEntity.status(404).body(Map.of("error", "not_found"));
        } catch (SecurityException e) {
            String msg = e.getMessage() == null ? "" : e.getMessage();
            if (msg.startsWith("Sujet invalide") || msg.startsWith("Compte introuvable")) {
                return ResponseEntity.status(401).body(Map.of("authenticated", false));
            }
            return ResponseEntity.status(403).body(Map.of("error", "forbidden"));
        }
        return ResponseEntity.ok(attendanceFacade.findAbsencesForLearner(learnerId));
    }

    @GetMapping("/summary")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> summary(@RequestParam UUID learnerId, HttpServletRequest request) {
        String subject = BffSubjectResolver.resolve(request).orElse(null);
        if (subject == null) {
            return ResponseEntity.status(401).body(Map.of("authenticated", false));
        }
        try {
            accountAccessGuard.assertCanReadLearner(subject, learnerId);
        } catch (EstablishmentPerimeterNotFoundException e) {
            return ResponseEntity.status(404).body(Map.of("error", "not_found"));
        } catch (SecurityException e) {
            String msg = e.getMessage() == null ? "" : e.getMessage();
            if (msg.startsWith("Sujet invalide") || msg.startsWith("Compte introuvable")) {
                return ResponseEntity.status(401).body(Map.of("authenticated", false));
            }
            return ResponseEntity.status(403).body(Map.of("error", "forbidden"));
        }
        var absences = attendanceFacade.findAbsencesForLearner(learnerId);
        return ResponseEntity.ok(Map.of("absencesCount", absences.size()));
    }

    @GetMapping("/classes")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Map<String, Object>>> listClasses() {
        return ResponseEntity.ok(academicStructureFacade.findAllSchoolClasses().stream()
                .<Map<String, Object>>map(c -> {
                    Map<String, Object> m = new java.util.HashMap<>();
                    m.put("id", c.idString());
                    m.put("etablissementId", c.etablissementId().toString());
                    m.put("codeClasse", c.codeClasse());
                    m.put("niveauOrdre", c.niveauOrdre());
                    m.put("schoolYearId", c.schoolYearId().toString());
                    m.put("actif", c.actif());
                    return m;
                }).toList());
    }

    @GetMapping("/establishments")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Map<String, Object>>> listEstablishments() {
        UUID accountId = accountIdResolver.currentAccountId();
        List<String> etabIds = establishmentPerimeterApi.allowedEstablishmentIds(accountId).stream().toList();
        return ResponseEntity.ok(etabIds.stream()
                .map(code -> Map.<String, Object>of(
                        "id", code,
                        "code", code,
                        "nom", "Établissement " + code
                ))
                .collect(Collectors.toList()));
    }

    @GetMapping("/school-years")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Map<String, Object>>> listSchoolYears(@RequestParam(required = false) UUID etablissementId) {
        List<SchoolYearView> years = etablissementId == null
                ? schoolYearFacade.listAllSchoolYears()
                : schoolYearFacade.listSchoolYearsByEtablissement(etablissementId);
        return ResponseEntity.ok(years.stream()
                .map(y -> Map.<String, Object>of(
                        "id", y.idString(),
                        "etablissementId", y.etablissementId().toString(),
                        "libelle", y.libelle(),
                        "dateDebut", y.dateDebut() == null ? null : y.dateDebut().toString(),
                        "dateFin", y.dateFin() == null ? null : y.dateFin().toString(),
                        "actif", y.actif(),
                        "cloturee", y.cloturee()
                ))
                .collect(Collectors.toList()));
    }
}
