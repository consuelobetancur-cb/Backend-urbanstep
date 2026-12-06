/** Define la autenticación JWT o las reglas de autorización de este servicio. */
package com.tiendazapatillas.productos.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.*;
import org.springframework.security.web.SecurityFilterChain;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/** Define la autenticación JWT o las reglas de autorización de este servicio. */
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    /** Comprueba la firma, el emisor y la vigencia de los JWT recibidos. */
    @Bean
    public JwtDecoder jwtDecoder(@Value("${jwt.secret:${JWT_SECRET}}") String secret,
                                 @Value("${jwt.issuer:${JWT_ISSUER:urbanstep}}") String issuer) {
        byte[] key = secret.getBytes(StandardCharsets.UTF_8);
        if (key.length < 32) throw new IllegalStateException("JWT_SECRET necesita al menos 32 bytes");
        MacAlgorithm alg = key.length >= 64 ? MacAlgorithm.HS512 : key.length >= 48 ? MacAlgorithm.HS384 : MacAlgorithm.HS256;
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(new SecretKeySpec(key, alg.getName())).macAlgorithm(alg).build();
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(new JwtTimestampValidator(Duration.ZERO),
                new JwtIssuerValidator(issuer), jwt -> jwt.getExpiresAt() != null && jwt.getSubject() != null
                && !jwt.getSubject().isBlank()
                ? OAuth2TokenValidatorResult.success() : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token"))));
        return decoder;
    }

    /** Configura rutas públicas, permisos por rol y autenticación JWT sin sesiones del servidor. */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("roles");
        roles.setAuthorityPrefix("ROLE_");
        return http.csrf(csrf -> csrf.disable()).cors(Customizer.withDefaults())
                .httpBasic(basic -> basic.disable())
                .formLogin(form -> form.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(jakarta.servlet.DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html", "/actuator/health").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/inventario/descontar").access((authentication, context) -> {
                            var principal = authentication.get();
                            boolean admin = principal.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_ADMINISTRADOR"));
                            boolean servicio = principal instanceof JwtAuthenticationToken token
                                    && "pagos".equals(token.getToken().getClaimAsString("service"))
                                    && "servicio:pagos".equals(token.getToken().getSubject())
                                    && "inventario:descontar".equals(token.getToken().getClaimAsString("scope"))
                                    && token.getToken().getAudience() != null
                                    && token.getToken().getAudience().contains("productos");
                            return new AuthorizationDecision(admin || servicio);
                        })
                        .requestMatchers(request -> org.springframework.security.core.context.SecurityContextHolder.getContext()
                                .getAuthentication() instanceof JwtAuthenticationToken token && token.getToken().getClaims().containsKey("service")).denyAll()
                        .requestMatchers(HttpMethod.GET, "/api/zapatillas/**", "/api/categoria/**", "/api/inventario", "/api/inventario/zapatilla/**",
                                "/api/promociones/activas", "/api/promociones/validar").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/suscripciones").permitAll()
                        .requestMatchers("/api/zapatillas/**", "/api/categoria/**", "/api/inventario/**", "/api/promociones/**").hasAnyRole("ADMIN", "ADMINISTRADOR")
                        .anyRequest().authenticated())
                .oauth2ResourceServer(resource -> resource.jwt(jwt -> jwt.jwtAuthenticationConverter(
                        token -> new JwtAuthenticationToken(token, roles.convert(token)))))
                .build();
    }
}
