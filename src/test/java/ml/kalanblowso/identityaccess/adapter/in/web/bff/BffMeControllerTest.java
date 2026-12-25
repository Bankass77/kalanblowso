package ml.kalanblowso.identityaccess.adapter.in.web.bff;

import ml.kalanblowso.identityaccess.api.ChildView;
import ml.kalanblowso.identityaccess.api.CurrentUserView;
import ml.kalanblowso.identityaccess.application.port.input.CurrentUserQueryUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class BffMeControllerTest {

    @Test
    void returnsCurrentUserWhenSessionHasSubject() throws Exception {
        CurrentUserQueryUseCase useCase = mock(CurrentUserQueryUseCase.class);
        UUID accountId = UUID.randomUUID();
        UUID learnerId = UUID.randomUUID();
        when(useCase.getCurrentUser(accountId.toString())).thenReturn(Optional.of(
                new CurrentUserView(accountId, "parent@example.com", "PARENT", List.of(new ChildView(learnerId, "MAT-1", true)))));
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new BffMeController(useCase)).build();

        mvc.perform(get("/bff/me").sessionAttr("bff.sub", accountId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountId").value(accountId.toString()))
                .andExpect(jsonPath("$.role").value("PARENT"))
                .andExpect(jsonPath("$.children[0].learnerId").value(learnerId.toString()));
    }

    @Test
    void returns401WhenNoSubject() throws Exception {
        CurrentUserQueryUseCase useCase = mock(CurrentUserQueryUseCase.class);
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new BffMeController(useCase)).build();

        mvc.perform(get("/bff/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.authenticated").value(false));
    }
}
