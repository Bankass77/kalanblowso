package ml.kalanblowso.studentregistry.infrastructure.adapter.in.rest;

import ml.kalanblowso.studentregistry.domain.model.LearnerIntrouvableException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Gestion centralisee des erreurs REST du registre des etudiants.
 * Transforme les exceptions métier en réponses HTTP explicites.
 */
@RestControllerAdvice
public class StudentRegistryExceptionHandler {

    @ExceptionHandler(LearnerIntrouvableException.class)
    public ProblemDetail handleLearnerIntrouvable(LearnerIntrouvableException ex) {
        return problem(HttpStatus.NOT_FOUND, "learner_not_found", ex.getMessage());
    }

    private ProblemDetail problem(HttpStatus status, String type, String detail) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setType(java.net.URI.create("https://api.kalanblowso.ml/errors/" + type));
        pd.setTitle(status.getReasonPhrase());
        Map<String, Object> props = new LinkedHashMap<>();
        props.put("timestamp", Instant.now().toString());
        props.put("status", status.value());
        props.put("error", type);
        props.put("message", detail);
        pd.setProperties(props);
        return pd;
    }
}
