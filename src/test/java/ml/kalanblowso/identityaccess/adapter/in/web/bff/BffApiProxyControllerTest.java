package ml.kalanblowso.identityaccess.adapter.in.web.bff;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class BffApiProxyControllerTest {

    @Test
    void forwardsApiRequestWithBearerTokenFromBffSession() throws Exception {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        BffController bffController = new BffController("http://backend", "http://backend", "client", "secret");
        BffApiProxyController controller = new BffApiProxyController(bffController, builder, "http://backend");
        MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();

        server.expect(requestTo("http://backend/api/attendance/summary"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer " + token()))
                .andRespond(withSuccess("{\"studentAbsences\":2}", MediaType.APPLICATION_JSON));

        mvc.perform(get("/bff/api/attendance/summary")
                        .sessionAttr("bff.accessToken", token()))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"studentAbsences\":2}"));

        server.verify();
    }

    private static String token() {
        String payload = Base64.getUrlEncoder().withoutPadding().encodeToString(
                ("{\"sub\":\"u1\",\"exp\":" + (Instant.now().getEpochSecond() + 3600) + "}")
                        .getBytes(StandardCharsets.UTF_8));
        return "header." + payload + ".sig";
    }
}
