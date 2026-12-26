package ml.kalanblowso.identityaccess.adapter.in.web.bff;

import jakarta.servlet.http.HttpServletRequest;
import ml.kalanblowso.identityaccess.api.CurrentUserView;
import ml.kalanblowso.identityaccess.application.port.input.CurrentUserQueryUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/bff")
public class BffMeController {

    private final CurrentUserQueryUseCase currentUserQueryUseCase;

    public BffMeController(CurrentUserQueryUseCase currentUserQueryUseCase) {
        this.currentUserQueryUseCase = currentUserQueryUseCase;
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(HttpServletRequest request) {
        return BffSubjectResolver.resolve(request)
                .flatMap(currentUserQueryUseCase::getCurrentUser)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(401).body(Map.of("authenticated", false)));
    }
}
