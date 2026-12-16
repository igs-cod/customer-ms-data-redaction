package br.edu.catolica.customer_ms.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity){
        var jwtConverter = new JwtAuthenticationConverter();
        jwtConverter.setJwtGrantedAuthoritiesConverter(new KeycloakRoleConverter());

        httpSecurity
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s ->
                        s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests( auth ->
                                auth.requestMatchers("/actuator/health/**").permitAll()
                                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                                        .requestMatchers(HttpMethod.POST,"/api/v1/customer/create").permitAll()
                                        .requestMatchers(HttpMethod.GET, "/api/v1/customer/{sellerId}").permitAll()
                                        .requestMatchers(HttpMethod.POST, "/api/v1/order/create").authenticated()
                                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauht ->
                        oauht.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtConverter)));
             return httpSecurity.build();
    }
}
