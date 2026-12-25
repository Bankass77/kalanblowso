package ml.kalanblowso.identityaccess.infrastructure.adapter.in.rest;

import jakarta.validation.Valid;
import ml.kalanblowso.identityaccess.application.command.CreateUserCmd;
import ml.kalanblowso.identityaccess.application.usecases.UserUseCase;
import ml.kalanblowso.identityaccess.domain.vo.UserId;
import org.jspecify.annotations.NonNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping(value = "/api/{version}/users", version = "1")
public class UserAdapter {

    private final UserUseCase userUseCase;

    public UserAdapter(UserUseCase userUseCase) {
        this.userUseCase = userUseCase;
    }

    @PostMapping(version = "1")
    public ResponseEntity<UserId> creer(@RequestBody @Valid CreateUserCmd cmd) {
        UserId id = userUseCase.creerUtilisateur(cmd);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().replaceQuery(null).path("/{id}").buildAndExpand(id.getId().toString()).toUri();
        return ResponseEntity.created(location).body(id);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Void> getById(@PathVariable @NonNull UserId id) {
        return ResponseEntity.noContent().build();
    }
}
