package ml.kalanblowso.identityaccess.infrastructure.adapter.in.rest;

import jakarta.validation.Valid;
import ml.kalanblowso.identityaccess.application.command.CreateUserCmd;
import ml.kalanblowso.identityaccess.application.command.UpdateUserCmd;
import ml.kalanblowso.identityaccess.application.usecases.UserUseCase;
import ml.kalanblowso.identityaccess.domain.dto.UserDto;
import ml.kalanblowso.identityaccess.domain.vo.UserId;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(value = "/api/{version}/users")
public class UserController {

    private final UserUseCase userUseCase;

    public UserController(UserUseCase userUseCase) {
        this.userUseCase = userUseCase;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserDto>> listerUtilisateurs() {
        return ResponseEntity.ok(userUseCase.listerUtilisateurs());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserId> creer(@RequestBody @Valid CreateUserCmd cmd) {
        UserId id = userUseCase.creerUtilisateur(cmd);
        URI location = URI.create("/api/1/users/" + id.getId().toString());
        return ResponseEntity.created(location).body(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> modifierUtilisateur(@PathVariable UUID id,
                                                    @RequestBody @Valid UpdateUserCmd cmd) {
        userUseCase.modifierUtilisateur(id, cmd);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> supprimerUtilisateur(@PathVariable UUID id) {
        userUseCase.supprimerUtilisateur(id);
        return ResponseEntity.noContent().build();
    }
}
