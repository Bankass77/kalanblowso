package ml.kalanblowso.academicstructure.infrastructure.adapter.in.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ml.kalanblowso.identityaccess.application.port.output.RoleAssignmentRepository;
import ml.kalanblowso.identityaccess.domain.model.RoleAssignment;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ProgramControllerMockMvcTest {

    private static final String ADMIN_ACCOUNT = "aaaaaaaa-0000-0000-0000-000000000001";
    private static final String TEACHER_ACCOUNT = "aaaaaaaa-0000-0000-0000-000000000002";
    private static final String OTHER_ACCOUNT = "aaaaaaaa-0000-0000-0000-000000000003";
    private static final String ETAB_A = "11111111-1111-1111-1111-111111111001";
    private static final String ETAB_B = "22222222-2222-2222-2222-222222222222";

    @Autowired MockMvc mockMvc;
    @Autowired JdbcTemplate jdbcTemplate;
    @Autowired RoleAssignmentRepository roleAssignmentRepository;
    @Autowired EntityManager entityManager;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUpPerimeters() {
        // 008 marked RAN by precondition on H2 in this env; ensure constraint exists for 409 test
        try { jdbcTemplate.execute("ALTER TABLE school_class ADD COLUMN IF NOT EXISTS program_level_id UUID"); } catch (Exception ignored) {}
        try { jdbcTemplate.execute("ALTER TABLE school_class ADD CONSTRAINT fk_sc_pl_test FOREIGN KEY (program_level_id) REFERENCES program_level(id)"); } catch (Exception ignored) {}
        // Admin A : ETABLISSEMENT A actif
        insertRoleAssignment(UUID.randomUUID().toString(), ADMIN_ACCOUNT, "ADMIN", "ETABLISSEMENT", ETAB_A, LocalDate.now().minusDays(1), null);
        // Enseignant : ETABLISSEMENT A actif
        insertRoleAssignment(UUID.randomUUID().toString(), TEACHER_ACCOUNT, "ENSEIGNANT", "ETABLISSEMENT", ETAB_A, LocalDate.now().minusDays(1), null);
    }

    @Test
    void sansSession_401() throws Exception {
        mockMvc.perform(get("/api/programs").param("etablissementId", ETAB_A))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = ADMIN_ACCOUNT, roles = "ELEVE")
    void eleve_403() throws Exception {
        mockMvc.perform(get("/api/programs").param("etablissementId", ETAB_A))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = ADMIN_ACCOUNT, roles = "PARENT")
    void parent_403() throws Exception {
        mockMvc.perform(get("/api/programs").param("etablissementId", ETAB_A))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = ADMIN_ACCOUNT, roles = "VIE_SCOLAIRE")
    void vieScolaire_403() throws Exception {
        mockMvc.perform(get("/api/programs").param("etablissementId", ETAB_A))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = TEACHER_ACCOUNT, roles = "ENSEIGNANT")
    void enseignant_getAutorise() throws Exception {
        mockMvc.perform(get("/api/programs").param("etablissementId", ETAB_A))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = TEACHER_ACCOUNT, roles = "ENSEIGNANT")
    void enseignant_postInterdit() throws Exception {
        mockMvc.perform(post("/api/programs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("etablissementId", ETAB_A, "code", "C1", "nom", "College"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = TEACHER_ACCOUNT, roles = "ENSEIGNANT")
    void enseignant_putInterdit() throws Exception {
        mockMvc.perform(put("/api/programs/" + UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("etablissementId", ETAB_A, "code", "C1", "nom", "College", "actif", true))))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = TEACHER_ACCOUNT, roles = "ENSEIGNANT")
    void enseignant_deleteInterdit() throws Exception {
        mockMvc.perform(delete("/api/programs/" + UUID.randomUUID()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = ADMIN_ACCOUNT, roles = "ADMIN")
    void admin_autreEtablissement_404() throws Exception {
        mockMvc.perform(get("/api/programs").param("etablissementId", ETAB_B))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = TEACHER_ACCOUNT, roles = "ENSEIGNANT")
    void enseignant_autreEtablissement_404() throws Exception {
        mockMvc.perform(get("/api/programs").param("etablissementId", ETAB_B))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = OTHER_ACCOUNT, roles = "ADMIN")
    void aucunEtablissementConnu_403() throws Exception {
        // OTHER_ACCOUNT n'a aucune attribution
        mockMvc.perform(get("/api/programs").param("etablissementId", ETAB_A))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = OTHER_ACCOUNT, roles = "ADMIN")
    void attributionExpiree_403() throws Exception {
        insertRoleAssignment(UUID.randomUUID().toString(), OTHER_ACCOUNT, "ADMIN", "ETABLISSEMENT", ETAB_A, LocalDate.now().minusDays(10), LocalDate.now().minusDays(1));
        mockMvc.perform(get("/api/programs").param("etablissementId", ETAB_A))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = OTHER_ACCOUNT, roles = "ADMIN")
    void perimetrePlateforme_403() throws Exception {
        insertRoleAssignment(UUID.randomUUID().toString(), OTHER_ACCOUNT, "ADMIN", "PLATEFORME", "GLOBAL", LocalDate.now().minusDays(1), null);
        mockMvc.perform(get("/api/programs").param("etablissementId", ETAB_A))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = ADMIN_ACCOUNT, roles = "ADMIN")
    void suppressionNiveauUtiliseParClasse_409_contrainteReelle() throws Exception {
        // créer programme
        String programBody = mockMvc.perform(post("/api/programs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("etablissementId", ETAB_A, "code", "COL-TEST", "nom", "College Test"))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String programId = objectMapper.readTree(programBody).get("id").asText();

        // créer niveau
        String levelBody = mockMvc.perform(post("/api/programs/" + programId + "/levels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("libelle", "3e", "ordre", 3))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String levelId = objectMapper.readTree(levelBody).get("id").asText();

        // insérer une classe qui référence ce niveau (contrainte FK réelle)
        entityManager.flush();
        UUID classId = UUID.randomUUID();
        UUID schoolYearId = UUID.randomUUID();
        jdbcTemplate.update("INSERT INTO school_class (id, etablissement_id, code_classe, niveau_ordre, actif, annee_scolaire, capacity, school_year_id, program_level_id) VALUES (?,?,?,?,?,?,?,?,?)",
                classId, UUID.fromString(ETAB_A), "TEST-3A-" + classId.toString().substring(0, 8), 3, true, "2026-2027", 30, schoolYearId, UUID.fromString(levelId));

        // suppression niveau utilisé -> 409
        mockMvc.perform(delete("/api/programs/" + programId + "/levels/" + levelId))
                .andExpect(status().isConflict());
    }

    @Test
    @WithMockUser(username = ADMIN_ACCOUNT, roles = "ADMIN")
    void niveauAutreProgramme_neRenvoiePas500() throws Exception {
        // programme A + niveau
        String pA = mockMvc.perform(post("/api/programs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("etablissementId", ETAB_A, "code", "PA", "nom", "Prog A"))))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String programA = objectMapper.readTree(pA).get("id").asText();
        String l = mockMvc.perform(post("/api/programs/" + programA + "/levels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("libelle", "3e", "ordre", 3))))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String levelId = objectMapper.readTree(l).get("id").asText();

        // programme B
        String pB = mockMvc.perform(post("/api/programs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("etablissementId", ETAB_A, "code", "PB", "nom", "Prog B"))))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String programB = objectMapper.readTree(pB).get("id").asText();

        // modifier le niveau de A via le programId de B -> pas 500
        mockMvc.perform(put("/api/programs/" + programB + "/levels/" + levelId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("libelle", "3e", "ordre", 3, "actif", true))))
                .andExpect(status().isBadRequest());

        // supprimer le niveau de A via le programId de B -> pas 500
        mockMvc.perform(delete("/api/programs/" + programB + "/levels/" + levelId))
                .andExpect(status().isBadRequest());
    }

    private void insertRoleAssignment(String id, String accountId, String role, String scopeType, String scopeId, LocalDate validFrom, LocalDate validTo) {
        roleAssignmentRepository.save(new RoleAssignment(new AccountId(UUID.fromString(accountId)), role, scopeType, scopeId, validFrom, validTo));
    }
}
