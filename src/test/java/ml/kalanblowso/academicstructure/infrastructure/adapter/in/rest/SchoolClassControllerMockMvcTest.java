package ml.kalanblowso.academicstructure.infrastructure.adapter.in.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import ml.kalanblowso.identityaccess.application.port.output.RoleAssignmentRepository;
import ml.kalanblowso.identityaccess.domain.model.RoleAssignment;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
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
class SchoolClassControllerMockMvcTest {

    private static final String ADMIN_ACCOUNT = "aaaaaaaa-0000-0000-0000-000000000011";
    private static final String OTHER_ACCOUNT = "aaaaaaaa-0000-0000-0000-000000000012";
    private static final String ETAB_A = "11111111-1111-1111-1111-111111111001";
    private static final String ETAB_B = "22222222-2222-2222-2222-222222222222";
    private static final String SY_A = "11111111-1111-1111-1111-111111111002";
    private static final String SY_B = "11111111-1111-1111-1111-111111111003";

    @Autowired MockMvc mockMvc;
    @Autowired JdbcTemplate jdbcTemplate;
    @Autowired RoleAssignmentRepository roleAssignmentRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        try { jdbcTemplate.execute("ALTER TABLE school_class ADD COLUMN IF NOT EXISTS program_level_id UUID"); } catch (Exception ignored) {}
        insertRoleAssignment(ADMIN_ACCOUNT, "ADMIN", "ETABLISSEMENT", ETAB_A);
        ensureSchoolYear(UUID.fromString(SY_A), ETAB_A, "2025-2026-A");
        ensureSchoolYear(UUID.fromString(SY_B), ETAB_B, "2025-2026-B");
    }

    @Test
    void sansSession_401() throws Exception {
        mockMvc.perform(get("/api/school-classes").param("establishmentId", ETAB_A).param("schoolYearId", SY_A))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = ADMIN_ACCOUNT, roles = "ELEVE")
    void roleNonAutorise_403() throws Exception {
        mockMvc.perform(get("/api/school-classes").param("establishmentId", ETAB_A).param("schoolYearId", SY_A))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = OTHER_ACCOUNT, roles = "ADMIN")
    void aucunEtablissementConnu_403() throws Exception {
        mockMvc.perform(get("/api/school-classes").param("establishmentId", ETAB_A).param("schoolYearId", SY_A))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = ADMIN_ACCOUNT, roles = "ADMIN")
    void get_autreEtablissement_404() throws Exception {
        mockMvc.perform(get("/api/school-classes").param("establishmentId", ETAB_B).param("schoolYearId", SY_A))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = ADMIN_ACCOUNT, roles = "ADMIN")
    void post_autreEtablissement_404() throws Exception {
        mockMvc.perform(post("/api/school-classes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "etablissementId", ETAB_B, "codeClasse", "X1", "niveauOrdre", 6,
                                "schoolYearId", SY_A, "capacite", 30))))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = ADMIN_ACCOUNT, roles = "ADMIN")
    void put_autreEtablissement_404() throws Exception {
        mockMvc.perform(put("/api/school-classes/" + UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "etablissementId", ETAB_B, "codeClasse", "X1", "niveauOrdre", 6,
                                "schoolYearId", SY_A, "capacite", 30, "actif", true))))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = ADMIN_ACCOUNT, roles = "ADMIN")
    void post_niveauAutreEtablissement_400() throws Exception {
        insertRoleAssignment(ADMIN_ACCOUNT, "ADMIN", "ETABLISSEMENT", ETAB_B);
        String p = mockMvc.perform(post("/api/programs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("etablissementId", ETAB_B, "code", "PB2", "nom", "Prog B"))))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String programId = objectMapper.readTree(p).get("id").asText();
        String l = mockMvc.perform(post("/api/programs/" + programId + "/levels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("libelle", "6e", "ordre", 6))))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String levelId = objectMapper.readTree(l).get("id").asText();

        mockMvc.perform(post("/api/school-classes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "etablissementId", ETAB_A, "codeClasse", "X2", "niveauOrdre", 6,
                                "schoolYearId", SY_A, "capacite", 30, "programLevelId", levelId))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = ADMIN_ACCOUNT, roles = "ADMIN")
    void put_anneeScolaireAutreEtablissement_400() throws Exception {
        // créer classe valide sur A
        String body = mockMvc.perform(post("/api/school-classes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "etablissementId", ETAB_A, "codeClasse", "A1", "niveauOrdre", 6,
                                "schoolYearId", SY_A, "capacite", 30))))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String classId = objectMapper.readTree(body).get("id").asText();

        // PUT avec année scolaire de l'établissement B
        mockMvc.perform(put("/api/school-classes/" + classId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "etablissementId", ETAB_A, "codeClasse", "A1", "niveauOrdre", 6,
                                "schoolYearId", SY_B, "capacite", 30, "actif", true))))
                .andExpect(status().isBadRequest());
    }



    private void insertRoleAssignment(String accountId, String role, String scopeType, String scopeId) {
        roleAssignmentRepository.save(new RoleAssignment(new AccountId(UUID.fromString(accountId)), role, scopeType, scopeId, LocalDate.now().minusDays(1), null));
    }

    private void ensureSchoolYear(UUID id, String etabId, String label) {
        Integer exists = jdbcTemplate.queryForObject("select count(*) from school_year where id = ?", Integer.class, id);
        if (exists != null && exists > 0) return;
        jdbcTemplate.update(
                "INSERT INTO school_year (id, etablissement_id, libelle, date_debut, date_fin, actif, cloturee) VALUES (?,?,?,?,?,?,?)",
                id, UUID.fromString(etabId), label, LocalDate.of(2025, 9, 1), LocalDate.of(2026, 6, 30), true, false);
    }
}
