package ml.kalanblowso.identityaccess.infrastructure.adapter.in.rest;

import ml.kalanblowso.identityaccess.application.command.CreateUserCmd;
import ml.kalanblowso.identityaccess.application.usecases.UserUseCase;
import ml.kalanblowso.identityaccess.domain.vo.UserId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/users")
public class UserAdapter {

    private final UserUseCase userUseCase;

    public UserAdapter(UserUseCase userUseCase) {
        this.userUseCase = userUseCase;
    }

    @PostMapping
    public ResponseEntity<UserId> creer(@RequestBody CreateUserCmd cmd) {
        UserId id = userUseCase.creerUtilisateur(cmd);
        return ResponseEntity.created(URI.create("/api/users/" + id)).body(id);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Void> getById(@PathVariable UserId id) {
        return ResponseEntity.noContent().build();
    }
}
