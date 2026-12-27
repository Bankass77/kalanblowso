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
class SubjectControllerMockMvcTest {

    private static final String ADMIN_ACCOUNT = "aaaaaaaa-0000-0000-0000-000000000021";
    private static final String TEACHER_ACCOUNT = "aaaaaaaa-0000-0000-0000-000000000023";
    private static final String OTHER_ACCOUNT = "aaaaaaaa-0000-0000-0000-000000000022";
    private static final String ETAB_A = "11111111-1111-1111-1111-111111111001";
    private static final String ETAB_B = "22222222-2222-2222-2222-222222222222";

    @Autowired MockMvc mockMvc;
    @Autowired RoleAssignmentRepository roleAssignmentRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        roleAssignmentRepository.save(new RoleAssignment(new AccountId(UUID.fromString(ADMIN_ACCOUNT)), "ADMIN", "ETABLISSEMENT", ETAB_A, LocalDate.now().minusDays(1), null));
        roleAssignmentRepository.save(new RoleAssignment(new AccountId(UUID.fromString(TEACHER_ACCOUNT)), "ENSEIGNANT", "ETABLISSEMENT", ETAB_A, LocalDate.now().minusDays(1), null));
    }

    @Test
    void sansSession_401() throws Exception {
        mockMvc.perform(get("/api/subjects").param("etablissementId", ETAB_A))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = ADMIN_ACCOUNT, roles = "ELEVE")
    void eleve_403() throws Exception {
        mockMvc.perform(get("/api/subjects").param("etablissementId", ETAB_A))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = OTHER_ACCOUNT, roles = "ADMIN")
    void aucunEtablissementConnu_403() throws Exception {
        mockMvc.perform(get("/api/subjects").param("etablissementId", ETAB_A))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = ADMIN_ACCOUNT, roles = "ADMIN")
    void get_autreEtablissement_404() throws Exception {
        mockMvc.perform(get("/api/subjects").param("etablissementId", ETAB_B))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = ADMIN_ACCOUNT, roles = "ADMIN")
    void post_autreEtablissement_404() throws Exception {
        mockMvc.perform(post("/api/subjects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "etablissementId", ETAB_B, "code", "X1", "libelle", "Test",
                                "obligatoire", true, "actif", true))))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = ADMIN_ACCOUNT, roles = "ADMIN")
    void post_codeEnDouble_409() throws Exception {
        // creer une premiere matiere
        mockMvc.perform(post("/api/subjects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "etablissementId", ETAB_A, "code", "DUP", "libelle", "Duplicata",
                                "obligatoire", true, "actif", true))))
                .andExpect(status().isCreated());

        // creer une seconde avec le meme code (minuscule, normalise en majuscule)
        mockMvc.perform(post("/api/subjects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "etablissementId", ETAB_A, "code", "dup", "libelle", "Duplicata 2",
                                "obligatoire", true, "actif", true))))
                .andExpect(status().isConflict());
    }

    @Test
    @WithMockUser(username = ADMIN_ACCOUNT, roles = "ADMIN")
    void post_matiereInactive_pasDeLiaison() throws Exception {
        // creer une matiere inactive
        String body = mockMvc.perform(post("/api/subjects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "etablissementId", ETAB_A, "code", "INACT", "libelle", "Inactive",
                                "obligatoire", true, "actif", false))))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String subjectId = objectMapper.readTree(body).get("id").asText();

        // creer un programme et un niveau (necessaires pour tenter une liaison)
        String p = mockMvc.perform(post("/api/programs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("etablissementId", ETAB_A, "code", "PG", "nom", "Prog"))))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String programId = objectMapper.readTree(p).get("id").asText();
        String l = mockMvc.perform(post("/api/programs/" + programId + "/levels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("libelle", "3e", "ordre", 3))))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String levelId = objectMapper.readTree(l).get("id").asText();

        // tenter de configurer un coefficient sur la matiere inactive -> 400
        mockMvc.perform(post("/api/programs/" + programId + "/levels/" + levelId + "/coefficients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "matiereId", subjectId, "coefficient", "3"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = ADMIN_ACCOUNT, roles = "ADMIN")
    void delete_matiereLiee_409() throws Exception {
        // creer matiere
        String b1 = mockMvc.perform(post("/api/subjects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "etablissementId", ETAB_A, "code", "LIE", "libelle", "Liee",
                                "obligatoire", true, "actif", true))))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String subjectId = objectMapper.readTree(b1).get("id").asText();

        // creer programme + niveau + lier la matiere
        String p = mockMvc.perform(post("/api/programs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("etablissementId", ETAB_A, "code", "PG2", "nom", "Prog2"))))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String programId = objectMapper.readTree(p).get("id").asText();
        String l = mockMvc.perform(post("/api/programs/" + programId + "/levels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("libelle", "6e", "ordre", 6))))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String levelId = objectMapper.readTree(l).get("id").asText();

        mockMvc.perform(post("/api/programs/" + programId + "/levels/" + levelId + "/coefficients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("matiereId", subjectId, "coefficient", "2"))))
                .andExpect(status().isCreated());

        // supprimer la matiere liee -> 409
        mockMvc.perform(delete("/api/subjects/" + subjectId))
                .andExpect(status().isConflict());
    }

    /* ---------- Enseignant : 403 en ecriture ---------- */

    @Test
    @WithMockUser(username = TEACHER_ACCOUNT, roles = "ENSEIGNANT")
    void enseignant_createSubject_403() throws Exception {
        mockMvc.perform(post("/api/subjects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "etablissementId", ETAB_A, "code", "T1", "libelle", "Test 1",
                                "obligatoire", true, "actif", true))))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = TEACHER_ACCOUNT, roles = "ENSEIGNANT")
    void enseignant_updateSubject_403() throws Exception {
        mockMvc.perform(put("/api/subjects/" + UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "etablissementId", ETAB_A, "code", "T2", "libelle", "Test 2",
                                "obligatoire", true, "actif", true))))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = TEACHER_ACCOUNT, roles = "ENSEIGNANT")
    void enseignant_deleteSubject_403() throws Exception {
        mockMvc.perform(delete("/api/subjects/" + UUID.randomUUID()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = TEACHER_ACCOUNT, roles = "ENSEIGNANT")
    void enseignant_createCoefficient_403() throws Exception {
        mockMvc.perform(post("/api/programs/" + UUID.randomUUID() + "/levels/" + UUID.randomUUID() + "/coefficients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "matiereId", UUID.randomUUID().toString(),
                                "coefficient", "2"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = TEACHER_ACCOUNT, roles = "ENSEIGNANT")
    void enseignant_deleteCoefficient_403() throws Exception {
        mockMvc.perform(delete("/api/programs/" + UUID.randomUUID()
                + "/levels/" + UUID.randomUUID() + "/coefficients/" + UUID.randomUUID()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = TEACHER_ACCOUNT, roles = "ENSEIGNANT")
    void enseignant_listSubjects_200() throws Exception {
        mockMvc.perform(get("/api/subjects?etablissementId=" + ETAB_A))
                .andExpect(status().isOk());
    }
}
