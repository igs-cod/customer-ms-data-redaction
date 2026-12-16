package br.edu.catolica.customer_ms.keycloak;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "keycloak")
public record KeycloakProperties(
        String baseUrl,
        String realm,
        String clientId,
        String clientSecret
) {

    @Override
    public String toString() {
        return "KeycloakProperties[baseUrl=" + baseUrl
                + ", realm=" + realm
                + ", clientId=" + clientId
                + ", clientSecret=***]";
    }
}
