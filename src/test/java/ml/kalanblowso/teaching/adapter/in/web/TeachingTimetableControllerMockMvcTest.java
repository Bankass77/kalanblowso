package ml.kalanblowso.teaching.adapter.in.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import ml.kalanblowso.identityaccess.application.port.output.RoleAssignmentRepository;
import ml.kalanblowso.identityaccess.domain.model.RoleAssignment;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TeachingTimetableControllerMockMvcTest {

    private static final String ADMIN_A = "aaaaaaaa-0000-0000-0000-000000000001";
    private static final String ADMIN_B = "aaaaaaaa-0000-0000-0000-000000000002";
    private static final String ADMIN_NO_ETAB = "aaaaaaaa-0000-0000-0000-000000000099";
    private static final String ENSEIGNANT_A = "aaaaaaaa-0000-0000-0000-000000000004";
    private static final String PARENT_A = "aaaaaaaa-0000-0000-0000-000000000005";
    private static final String ELEVE_A = "aaaaaaaa-0000-0000-0000-000000000006";
    private static final String VS_A = "aaaaaaaa-0000-0000-0000-000000000007";
    private static final String ETAB_A = "11111111-1111-1111-1111-111111111001";
    private static final String ETAB_B = "22222222-2222-2222-2222-222222222222";
    private static final String CLASS_A = "33333333-3333-3333-3333-333333333301";
    private static final String CLASS_B = "33333333-3333-3333-3333-333333333302";
    private static final String SUBJECT_A = "44444444-4444-4444-4444-444444444401";
    private static final String SUBJECT_B = "44444444-4444-4444-4444-444444444402";
    private static final String SY_A = "55555555-5555-5555-5555-555555555501";
    private static final String SY_B = "55555555-5555-5555-5555-555555555502";
    private static final String SLOT_A = "66666666-6666-6666-6666-666666666601";
    private static final String SLOT_B = "66666666-6666-6666-6666-666666666602";

    @Autowired MockMvc mockMvc;
    @Autowired JdbcTemplate jdbcTemplate;
    @Autowired RoleAssignmentRepository roleAssignmentRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setup() {
        insertRoleAssignment(ADMIN_A, "ADMIN", "ETABLISSEMENT", ETAB_A);
        insertRoleAssignment(ADMIN_B, "ADMIN", "ETABLISSEMENT", ETAB_B);
        insertRoleAssignment(ENSEIGNANT_A, "ENSEIGNANT", "ETABLISSEMENT", ETAB_A);
        insertRoleAssignment(PARENT_A, "PARENT", "ETABLISSEMENT", ETAB_A);
        insertRoleAssignment(ELEVE_A, "ELEVE", "ETABLISSEMENT", ETAB_A);
        insertRoleAssignment(VS_A, "VIE_SCOLAIRE", "ETABLISSEMENT", ETAB_A);

        jdbcTemplate.update("MERGE INTO school_year (id, etablissement_id, libelle, date_debut, date_fin, actif, cloturee) KEY(id) VALUES (?,?,?,?,?,?,?)",
                UUID.fromString(SY_A), UUID.fromString(ETAB_A), "2026-2027", LocalDate.of(2026,9,1), LocalDate.of(2027,6,30), true, false);
        jdbcTemplate.update("MERGE INTO school_year (id, etablissement_id, libelle, date_debut, date_fin, actif, cloturee) KEY(id) VALUES (?,?,?,?,?,?,?)",
                UUID.fromString(SY_B), UUID.fromString(ETAB_B), "2026-2027", LocalDate.of(2026,9,1), LocalDate.of(2027,6,30), true, false);

        jdbcTemplate.update("MERGE INTO school_class (id, etablissement_id, code_classe, niveau_ordre, actif, school_year_id, capacity, annee_scolaire) KEY(id) VALUES (?,?,?,?,?,?,?,?)",
                UUID.fromString(CLASS_A), UUID.fromString(ETAB_A), "3A", 3, true, UUID.fromString(SY_A), 30, "2026-2027");
        jdbcTemplate.update("MERGE INTO school_class (id, etablissement_id, code_classe, niveau_ordre, actif, school_year_id, capacity, annee_scolaire) KEY(id) VALUES (?,?,?,?,?,?,?,?)",
                UUID.fromString(CLASS_B), UUID.fromString(ETAB_B), "3B", 3, true, UUID.fromString(SY_B), 30, "2026-2027");

        jdbcTemplate.update("MERGE INTO subject (id, etablissement_id, code, libelle, obligatoire, actif) KEY(id) VALUES (?,?,?,?,?,?)",
                UUID.fromString(SUBJECT_A), UUID.fromString(ETAB_A), "MAT", "Maths", true, true);
        jdbcTemplate.update("MERGE INTO subject (id, etablissement_id, code, libelle, obligatoire, actif) KEY(id) VALUES (?,?,?,?,?,?)",
                UUID.fromString(SUBJECT_B), UUID.fromString(ETAB_B), "MAT", "Maths", true, true);

        jdbcTemplate.update("MERGE INTO timetable (id, class_id, day_date, start_time, end_time, subject_id, subject_label, teacher_id, room_id, period, status, moved_note, replaces_slot_id) KEY(id) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)",
                UUID.fromString(SLOT_A), UUID.fromString(CLASS_A), LocalDate.of(2026,10,1), java.time.LocalTime.of(8,0), java.time.LocalTime.of(9,0), UUID.fromString(SUBJECT_A), "Maths", null, "S1", "P1", "PLANNED", null, null);
        jdbcTemplate.update("MERGE INTO timetable (id, class_id, day_date, start_time, end_time, subject_id, subject_label, teacher_id, room_id, period, status, moved_note, replaces_slot_id) KEY(id) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)",
                UUID.fromString(SLOT_B), UUID.fromString(CLASS_B), LocalDate.of(2026,10,1), java.time.LocalTime.of(8,0), java.time.LocalTime.of(9,0), UUID.fromString(SUBJECT_B), "Maths", null, "S1", "P1", "PLANNED", null, null);
    }

    private void insertRoleAssignment(String account, String role, String scopeType, String scopeId) {
        roleAssignmentRepository.save(new RoleAssignment(new AccountId(UUID.fromString(account)), role, scopeType, scopeId, LocalDate.now().minusDays(1), null));
    }

    private String validBody(String classId, String subjectId) throws Exception {
        return objectMapper.writeValueAsString(Map.of(
                "classId", classId,
                "dayDate", "2026-10-02",
                "startTime", "10:00:00",
                "endTime", "11:00:00",
                "subjectId", subjectId,
                "subjectLabel", "Maths",
                "roomId", "S2",
                "period", "P1"
        ));
    }

    @Test
    void getSansSession_401() throws Exception {
        mockMvc.perform(get("/api/school-classes/" + CLASS_A + "/timetable").param("from", "2026-10-01").param("to", "2026-10-07"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = ADMIN_NO_ETAB, roles = "ADMIN")
    void getSansEtablissement_403() throws Exception {
        mockMvc.perform(get("/api/school-classes/" + CLASS_A + "/timetable").param("from", "2026-10-01").param("to", "2026-10-07"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = ADMIN_A, roles = "ADMIN")
    void getAdminAutreEtablissement_404() throws Exception {
        mockMvc.perform(get("/api/school-classes/" + CLASS_B + "/timetable").param("from", "2026-10-01").param("to", "2026-10-07"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = ENSEIGNANT_A, roles = "ENSEIGNANT")
    void getEnseignant_403() throws Exception {
        mockMvc.perform(get("/api/school-classes/" + CLASS_A + "/timetable").param("from", "2026-10-01").param("to", "2026-10-07"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = PARENT_A, roles = "PARENT")
    void getParent_403() throws Exception {
        mockMvc.perform(get("/api/school-classes/" + CLASS_A + "/timetable").param("from", "2026-10-01").param("to", "2026-10-07"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = ELEVE_A, roles = "ELEVE")
    void getEleve_403() throws Exception {
        mockMvc.perform(get("/api/school-classes/" + CLASS_A + "/timetable").param("from", "2026-10-01").param("to", "2026-10-07"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = VS_A, roles = "VIE_SCOLAIRE")
    void getVieScolaire_403() throws Exception {
        mockMvc.perform(get("/api/school-classes/" + CLASS_A + "/timetable").param("from", "2026-10-01").param("to", "2026-10-07"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = ADMIN_A, roles = "ADMIN")
    void postClasseAutreEtablissement_404() throws Exception {
        mockMvc.perform(post("/api/school-classes/" + CLASS_B + "/timetable").contentType(MediaType.APPLICATION_JSON).content(validBody(CLASS_B, SUBJECT_B)))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = ADMIN_A, roles = "ADMIN")
    void postMatiereAutreEtablissement_404() throws Exception {
        mockMvc.perform(post("/api/school-classes/" + CLASS_A + "/timetable").contentType(MediaType.APPLICATION_JSON).content(validBody(CLASS_A, SUBJECT_B)))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = ADMIN_A, roles = "ADMIN")
    void putCreneauAutreEtablissement_404() throws Exception {
        mockMvc.perform(put("/api/timetables/" + SLOT_B).contentType(MediaType.APPLICATION_JSON).content(validBody(CLASS_B, SUBJECT_B)))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = ADMIN_A, roles = "ADMIN")
    void deleteCreneauAutreEtablissement_404() throws Exception {
        mockMvc.perform(delete("/api/timetables/" + SLOT_B))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = ADMIN_A, roles = "ADMIN")
    void cancelCreneauAutreEtablissement_404() throws Exception {
        mockMvc.perform(post("/api/timetables/" + SLOT_B + "/cancel"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = ADMIN_A, roles = "ADMIN")
    void reactivateCreneauAutreEtablissement_404() throws Exception {
        mockMvc.perform(post("/api/timetables/" + SLOT_B + "/reactivate"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = ADMIN_A, roles = "ADMIN")
    void moveCreneauAutreEtablissement_404() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "newDayDate", "2026-10-02",
                "newStartTime", "10:00:00",
                "newEndTime", "11:00:00",
                "newRoomId", "S2",
                "newPeriod", "P1"
        ));
        mockMvc.perform(post("/api/timetables/" + SLOT_B + "/move").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = ADMIN_A, roles = "ADMIN")
    void putCreneauIntrouvable_404() throws Exception {
        mockMvc.perform(put("/api/timetables/" + UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON).content(validBody(CLASS_A, SUBJECT_A)))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = ADMIN_A, roles = "ADMIN")
    void duplicatePreviewAutreEtablissement_404() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "sourceWeekStart", "2026-09-07",
                "targetStart", "2026-09-14",
                "targetEnd", "2026-09-20",
                "excludedWeekStarts", java.util.List.of()
        ));
        mockMvc.perform(post("/api/school-classes/" + CLASS_B + "/timetable/duplicate/preview").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = ADMIN_NO_ETAB, roles = "ADMIN")
    void duplicatePreviewSansEtablissement_403() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "sourceWeekStart", "2026-09-07",
                "targetStart", "2026-09-14",
                "targetEnd", "2026-09-20",
                "excludedWeekStarts", java.util.List.of()
        ));
        mockMvc.perform(post("/api/school-classes/" + CLASS_A + "/timetable/duplicate/preview").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = ADMIN_A, roles = "ADMIN")
    void duplicatePreviewNonMonday_400() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "sourceWeekStart", "2026-09-08",
                "targetStart", "2026-09-14",
                "targetEnd", "2026-09-20",
                "excludedWeekStarts", java.util.List.of()
        ));
        mockMvc.perform(post("/api/school-classes/" + CLASS_A + "/timetable/duplicate/preview").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = ADMIN_A, roles = "ADMIN")
    void duplicatePreviewOk_200() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "sourceWeekStart", "2026-09-07",
                "targetStart", "2026-09-14",
                "targetEnd", "2026-09-20",
                "excludedWeekStarts", java.util.List.of()
        ));
        mockMvc.perform(post("/api/school-classes/" + CLASS_A + "/timetable/duplicate/preview").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk());
    }
}
