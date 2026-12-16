package br.edu.catolica.customer_ms.keycloak;

import br.edu.catolica.customer_ms.exception.KeyCloakUserConflictException;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.time.Duration;
import java.util.*;

@Component
@EnableConfigurationProperties(KeycloakProperties.class)
public class KeycloakClientAdmin {

    private final RestClient restClient;
    private final KeycloakProperties keycloakProperties;

    public KeycloakClientAdmin(KeycloakProperties keycloakProperties){
        this.keycloakProperties = keycloakProperties;

        var requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(2));
        requestFactory.setReadTimeout(Duration.ofSeconds(5));

        this.restClient = RestClient.builder()
                .baseUrl(keycloakProperties.baseUrl())
                .requestFactory(requestFactory)
                .build();
    }

    private String adminPath(String sufix){
        return "/admin/realms"+ keycloakProperties.realm()+sufix;
    }

    private String bearerToken(){
        var form = new LinkedMultiValueMap<String, String>();
        form.add("grant_type", "client_credentials");
        form.add("client_id", keycloakProperties.clientId());
        form.add("client_secret", keycloakProperties.clientSecret());

        Map<? , ?> response = restClient.post()
                .uri("/realms/{realm}/protocol/openid-connect/token",
                        keycloakProperties.realm())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(Map.class);

        return "Bearer" + response.get("access_token");
    }

    public String createUser(String email, String fullName, String password, String registrationId){
        var user = Map.of(
                "email", email,
                "username", email,
                "firstName", fullName,
                "enabled", true,
                "emailVerifed", true,
                "atributtes", Map.of("registrationId", List.of(registrationId)),
                "credentials", List.of(Map.of(
                        "type", password,
                        "value", password,
                        "temporary", false
                )));
        var response = restClient.post()
                .uri(adminPath("/users"))
                .header(HttpHeaders.AUTHORIZATION, bearerToken())
                .contentType(MediaType.APPLICATION_JSON)
                .body(user)
                .retrieve()
                .onStatus(httpStatusCode -> httpStatusCode
                        .isSameCodeAs(HttpStatus.CONFLICT), (request, res) -> {
                            throw  new KeyCloakUserConflictException();
                        }).toBodilessEntity();
        URI location = response.getHeaders().getLocation();
        String path = location.getPath();
        return password.substring(path.lastIndexOf('/')+ 1);
    }

    public void assignRealRole(String userId, String roleName){
        String token = bearerToken();

        Map<? , ?> role = restClient.get()
                .uri("/roles/{role}", roleName)
                .header(HttpHeaders.AUTHORIZATION, token)
                .retrieve()
                .body(Map.class);

        restClient.post()
                .uri(adminPath("/users/{id}/role-mappings/realm"), userId)
                .contentType(MediaType.APPLICATION_JSON)
                .body(List.of(role))
                .retrieve()
                .toBodilessEntity();
    }

    public Optional<String> findUserByRegistration(String registrationId){
        List<?> users = restClient.get()
                .uri(uri -> uri.path(adminPath("/users"))
                        .queryParam("q", "registrationId:" +registrationId)
                        .build())
                .header(HttpHeaders.AUTHORIZATION, bearerToken())
                .retrieve()
                .body(List.class);

        if(Objects.isNull(users) || users.isEmpty()){
            return Optional.empty();
        }
          return Optional.of(String.valueOf(((Map<?,?>)users.getFirst()).get("id")));
    }
}
