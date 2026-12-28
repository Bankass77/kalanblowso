package ml.kalanblowso.identityaccess.adapter.in.web.bff;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.http.ResponseEntity;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class BffControllerCallbackTest {

    @Test
    void callback_regeneratesSessionIdBeforeStoringTokens() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("bff.oauth.state", "state1");
        session.setAttribute("bff.oauth.verifier", "verifier1");
        String beforeId = session.getId();

        AtomicBoolean tokenStored = new AtomicBoolean(false);
        AtomicReference<String> idAtStoreTime = new AtomicReference<>();
        AtomicReference<String> tokenAtStoreTime = new AtomicReference<>();

        BffController controller = new BffController("http://localhost:8080", "http://localhost:8080", "client", "secret") {
            @Override
            JsonNode exchangeToken(Map<String, String> form) {
                return JsonMapper.builder().build().readTree("{\"access_token\":\"at\",\"refresh_token\":\"rt\",\"id_token\":\"eyJhbGciOiJub25lIn0.eyJzdWIiOiJ1MSJ9.\"}");
            }
            @Override
            void storeTokens(HttpSession s, JsonNode tokens) {
                super.storeTokens(s, tokens);
                tokenStored.set(true);
                idAtStoreTime.set(s.getId());
                tokenAtStoreTime.set((String) s.getAttribute("bff.accessToken"));
            }
        };

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setSession(session);

        ResponseEntity<String> response = controller.callback("code1", "state1", null, request);

        assertThat(response.getStatusCode().value()).isEqualTo(302);
        assertThat(tokenStored.get()).isTrue();
        // session id changed
        assertThat(idAtStoreTime.get()).isNotEqualTo(beforeId);
        // tokens stored in the (new) session
        assertThat(tokenAtStoreTime.get()).isEqualTo("at");
        assertThat(session.getAttribute("bff.accessToken")).isEqualTo("at");
    }
}
