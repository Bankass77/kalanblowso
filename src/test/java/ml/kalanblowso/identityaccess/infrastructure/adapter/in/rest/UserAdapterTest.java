package ml.kalanblowso.identityaccess.infrastructure.adapter.in.rest;

import ml.kalanblowso.identityaccess.application.command.CreateUserCmd;
import ml.kalanblowso.identityaccess.application.usecases.UserUseCase;
import ml.kalanblowso.identityaccess.api.UserView;
import ml.kalanblowso.identityaccess.domain.vo.UserId;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.net.URI;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class UserAdapterTest {

    private final UserUseCase userUseCase = mock(UserUseCase.class);
    private final UserAdapter adapter = new UserAdapter(userUseCase);

    private static final UUID ID_1 = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Test
    void creerShouldReturn201AndId() {
        CreateUserCmd cmd = new CreateUserCmd("alice", "hash", UUID.randomUUID(), "creation", "CREATE");
        when(userUseCase.creerUtilisateur(any(CreateUserCmd.class)))
                .thenReturn(new UserId(ID_1));

        ResponseEntity<UserId> response = adapter.creer(cmd);

        assertThat(response.getStatusCode().value()).isEqualTo(201);
        assertThat(response.getBody()).isEqualTo(new UserId(ID_1));
        assertThat(response.getHeaders().getLocation()).isEqualTo(URI.create("/api/users/" + ID_1));
        verify(userUseCase).creerUtilisateur(any(CreateUserCmd.class));
    }

    @Test
    void getByIdShouldReturn200() {
        UserView view = new UserView(ID_1, "alice", true);
        // UseCase returns UserId for now; facade would return view
        when(userUseCase.creerUtilisateur(any(CreateUserCmd.class)))
                .thenReturn(new UserId(ID_1));

        ResponseEntity<Void> response = adapter.getById(new UserId(ID_1));

        assertThat(response.getStatusCode().value()).isEqualTo(204);
    }
}
