package ml.kalanblowso.identityaccess.adapter.in.web.bff;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.net.URI;

@RestController
@RequestMapping("/bff/api")
public class BffApiProxyController {

    private final BffController bffController;
    private final RestClient restClient;
    private final String baseUrl;

    @Autowired
    public BffApiProxyController(BffController bffController,
            @Value("${app.bff.base-url:http://localhost:8080}") String baseUrl) {
        this(bffController, RestClient.builder(), baseUrl);
    }

    BffApiProxyController(BffController bffController, RestClient.Builder builder, String baseUrl) {
        this.bffController = bffController;
        this.baseUrl = baseUrl;
        this.restClient = builder.build();
    }

    @RequestMapping(value = "/**")
    public ResponseEntity<byte[]> proxy(HttpServletRequest request,
                                        @RequestBody(required = false) byte[] body) {
        BffController.ResolvedToken token = bffController.resolveAccessToken(request);
        if (!token.valid()) {
            return ResponseEntity.status(token.error().getStatusCode())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(token.error().getBody() instanceof byte[] b ? b : toJson(token.error().getBody()));
        }

        String path = request.getRequestURI().substring(request.getContextPath().length());
        String apiPath = path.substring("/bff".length()); // /api/...
        String query = request.getQueryString();
        String target = baseUrl + apiPath + (query == null || query.isBlank() ? "" : "?" + query);

        RestClient.RequestBodySpec spec = restClient.method(HttpMethod.valueOf(request.getMethod()))
                .uri(URI.create(target))
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token.accessToken());
        String contentType = request.getContentType();
        if (contentType != null && body != null && body.length > 0) {
            spec = spec.contentType(MediaType.parseMediaType(contentType));
        }
        String accept = request.getHeader(HttpHeaders.ACCEPT);
        if (accept != null) {
            spec = spec.header(HttpHeaders.ACCEPT, accept);
        }
        if (body != null && body.length > 0) {
            spec = spec.body(body);
        }

        try {
            return spec.retrieve().toEntity(byte[].class);
        } catch (RestClientResponseException e) {
            MediaType responseType = e.getResponseHeaders() != null && e.getResponseHeaders().getContentType() != null
                    ? e.getResponseHeaders().getContentType() : MediaType.APPLICATION_JSON;
            byte[] responseBody = e.getResponseBodyAsByteArray();
            return ResponseEntity.status(e.getStatusCode()).contentType(responseType).body(responseBody);
        }
    }

    private byte[] toJson(Object body) {
        try {
            return tools.jackson.databind.json.JsonMapper.builder().build().writeValueAsBytes(body);
        } catch (Exception e) {
            return "{\"authenticated\":false}".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        }
    }
}
