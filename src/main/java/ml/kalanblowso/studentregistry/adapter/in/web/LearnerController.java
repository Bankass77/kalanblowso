package ml.kalanblowso.studentregistry.adapter.in.web;

import ml.kalanblowso.studentregistry.application.port.output.LearnerRepository;
import ml.kalanblowso.studentregistry.domain.model.Learner;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/learners")
public class LearnerController {

    private final LearnerRepository learnerRepository;

    public LearnerController(LearnerRepository learnerRepository) {
        this.learnerRepository = learnerRepository;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('VIE_SCOLAIRE')")
    public ResponseEntity<List<Map<String, Object>>> list(@RequestParam(required = false) String q) {
        List<Learner> learners = learnerRepository.findAll();
        String query = q == null ? "" : q.trim().toLowerCase();
        return ResponseEntity.ok(learners.stream()
                .filter(l -> query.isEmpty()
                        || l.matricule().toLowerCase().contains(query)
                        || l.personne().nom().toLowerCase().contains(query)
                        || l.personne().prenoms().toLowerCase().contains(query))
                .limit(100)
                .map(l -> Map.<String, Object>of(
                        "id", l.id().getId().toString(),
                        "matricule", l.matricule(),
                        "nom", l.personne().nom(),
                        "prenoms", l.personne().prenoms(),
                        "statutActif", l.statutActif()
                ))
                .toList());
    }
}
