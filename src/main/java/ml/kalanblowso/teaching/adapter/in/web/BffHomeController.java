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
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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
    private final JdbcTemplate jdbcTemplate;

    public BffHomeController(AccountAccessGuard accountAccessGuard,
                             EnrollmentFacade enrollmentFacade,
                             TeachingFacade teachingFacade,
                             AttendanceFacade attendanceFacade,
                             AcademicStructureFacade academicStructureFacade,
                             SchoolYearFacade schoolYearFacade,
                             EstablishmentPerimeterApi establishmentPerimeterApi,
                             CurrentAccountIdResolver accountIdResolver,
                             JdbcTemplate jdbcTemplate) {
        this.accountAccessGuard = accountAccessGuard;
        this.enrollmentFacade = enrollmentFacade;
        this.teachingFacade = teachingFacade;
        this.attendanceFacade = attendanceFacade;
        this.academicStructureFacade = academicStructureFacade;
        this.schoolYearFacade = schoolYearFacade;
        this.establishmentPerimeterApi = establishmentPerimeterApi;
        this.accountIdResolver = accountIdResolver;
        this.jdbcTemplate = jdbcTemplate;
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
        List<String> refs = establishmentPerimeterApi.allowedEstablishmentIds(accountId).stream().toList();
        return ResponseEntity.ok(refs.stream()
                .map(ref -> {
                    EstablishmentInfo info = resolveEstablishment(ref);
                    String code = info.code() != null && !info.code().isBlank() ? info.code() : ref;
                    String nom = info.nom() != null && !info.nom().isBlank() ? info.nom() : code;
                    // id = code (réf. publique non-UUID) ; l'UUID réel n'est jamais exposé
                    return Map.<String, Object>of("id", code, "code", code, "nom", nom);
                })
                .collect(Collectors.toList()));
    }

    @GetMapping("/school-years")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Map<String, Object>>> listSchoolYears(@RequestParam(required = false) String etablissementId) {
        UUID etabUuid = resolveEstablishmentUuid(etablissementId);
        List<SchoolYearView> years = etabUuid == null
                ? schoolYearFacade.listAllSchoolYears()
                : schoolYearFacade.listSchoolYearsByEtablissement(etabUuid);
        return ResponseEntity.ok(years.stream()
                .map(y -> {
                    Map<String, Object> m = new java.util.HashMap<>();
                    m.put("id", y.idString());
                    m.put("libelle", y.libelle());
                    m.put("dateDebut", y.dateDebut() == null ? null : y.dateDebut().toString());
                    m.put("dateFin", y.dateFin() == null ? null : y.dateFin().toString());
                    m.put("actif", y.actif());
                    m.put("cloturee", y.cloturee());
                    return m;
                })
                .collect(Collectors.toList()));
    }

    private record EstablishmentInfo(String code, String nom) {}

    private EstablishmentInfo resolveEstablishment(String ref) {
        if (ref == null || ref.isBlank()) return new EstablishmentInfo(ref, ref);
        // Résolution serveur par code (réf. publique) ; fallback par id UUID seulement si le périmètre stocke un UUID
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "select code, nom_officiel, nom_usuel from etablissement where lower(code) = lower(?) limit 1", ref);
        if (rows.isEmpty() && isUuid(ref)) {
            rows = jdbcTemplate.queryForList(
                    "select code, nom_officiel, nom_usuel from etablissement where id = ? limit 1", UUID.fromString(ref));
        }
        if (rows.isEmpty()) return new EstablishmentInfo(ref, ref);
        Map<String, Object> r = rows.get(0);
        String code = asString(r.get("code"));
        String nom = firstNonBlank(asString(r.get("nom_officiel")), asString(r.get("nom_usuel")), code);
        return new EstablishmentInfo(code != null ? code : ref, nom);
    }

    private UUID resolveEstablishmentUuid(String ref) {
        if (ref == null || ref.isBlank()) return null;
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "select id from etablissement where lower(code) = lower(?) limit 1", ref);
        if (rows.isEmpty() && isUuid(ref)) {
            rows = jdbcTemplate.queryForList("select id from etablissement where id = ? limit 1", UUID.fromString(ref));
        }
        if (rows.isEmpty()) return null;
        Object id = rows.get(0).get("id");
        if (id instanceof UUID u) return u;
        return UUID.fromString(String.valueOf(id));
    }

    private static boolean isUuid(String v) {
        try { UUID.fromString(v); return true; } catch (Exception e) { return false; }
    }

    private static String asString(Object v) { return v == null ? null : String.valueOf(v); }

    private static String firstNonBlank(String... values) {
        if (values == null) return null;
        for (String v : values) { if (v != null && !v.isBlank()) return v; }
        return null;
    }
}
