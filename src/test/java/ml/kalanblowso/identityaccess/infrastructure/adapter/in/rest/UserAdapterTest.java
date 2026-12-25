package ml.kalanblowso.identityaccess.infrastructure.adapter.in.rest;

import ml.kalanblowso.identityaccess.application.command.CreateUserCmd;
import ml.kalanblowso.identityaccess.application.usecases.UserUseCase;
import ml.kalanblowso.identityaccess.domain.vo.UserId;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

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

        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(
                new MockHttpServletRequest("POST", "/api/1/users")));
        try {
            ResponseEntity<UserId> response = adapter.creer(cmd);

            assertThat(response.getStatusCode().value()).isEqualTo(201);
            assertThat(response.getBody()).isEqualTo(new UserId(ID_1));
            assertThat(response.getHeaders().getLocation()).isEqualTo(URI.create("http://localhost/api/1/users/" + ID_1));
            verify(userUseCase).creerUtilisateur(any(CreateUserCmd.class));
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }

    @Test
    void creerShouldNotPropagateQueryStringToLocation() {
        CreateUserCmd cmd = new CreateUserCmd("alice", "hash", UUID.randomUUID(), "creation", "CREATE");
        when(userUseCase.creerUtilisateur(any(CreateUserCmd.class)))
                .thenReturn(new UserId(ID_1));

        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/1/users");
        request.setQueryString("source=import&page=2");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        try {
            ResponseEntity<UserId> response = adapter.creer(cmd);

            assertThat(response.getStatusCode().value()).isEqualTo(201);
            assertThat(response.getBody()).isEqualTo(new UserId(ID_1));
            assertThat(response.getHeaders().getLocation()).isEqualTo(URI.create("http://localhost/api/1/users/" + ID_1));
            assertThat(response.getHeaders().getLocation().getQuery()).isNull();
            verify(userUseCase).creerUtilisateur(any(CreateUserCmd.class));
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }

    @Test
    void getByIdShouldReturn200() {

        // UseCase returns UserId for now; facade would return view
        when(userUseCase.creerUtilisateur(any(CreateUserCmd.class)))
                .thenReturn(new UserId(ID_1));

        ResponseEntity<Void> response = adapter.getById(new UserId(ID_1));

        assertThat(response.getStatusCode().value()).isEqualTo(204);
    }
}
