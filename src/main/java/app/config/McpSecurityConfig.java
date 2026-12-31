package app.config;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Configuration
public class McpSecurityConfig {

    private final String apiToken;

    public McpSecurityConfig(
            @Value("${tracker.mcp.token:}") String apiToken) {

        this.apiToken = apiToken;
    }

    @Bean
    @Order(1) //evaluate the MCP security configuration before your existing web security configuration.
    public SecurityFilterChain mcpSecurityFilterChain(
            HttpSecurity http) throws Exception {

        return http

                .securityMatcher("/mcp", "/mcp/**")

                .csrf(csrf -> csrf.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .requestCache(cache -> cache.disable())

                .formLogin(form -> form.disable())

                .httpBasic(basic -> basic.disable())

                .logout(logout -> logout.disable())

                .authorizeHttpRequests(auth -> auth

                        .anyRequest()
                        .access((authentication, context) ->
                                new AuthorizationDecision(
                                        isAuthorized(context.getRequest())
                                )
                        )
                )

                .exceptionHandling(errors -> errors

                        .authenticationEntryPoint(
                                (request, response, exception) -> {

                                    response.setHeader(
                                            "WWW-Authenticate",
                                            "Bearer"
                                    );

                                    response.setStatus(401);
                                }
                        )

                        .accessDeniedHandler(
                                (request, response, exception) ->
                                        response.setStatus(403)
                        )
                )

                .build();
    }

    private boolean isAuthorized(HttpServletRequest request) {

        if (apiToken.isBlank()) {
            return false;
        }

        // This first version supports non-browser MCP clients.
        if (request.getHeader("Origin") != null) {
            return false;
        }

        String authorization = request.getHeader("Authorization");

        if (authorization == null ||
                !authorization.startsWith("Bearer ")) {

            return false;
        }

        String providedToken = authorization.substring(7);

        return MessageDigest.isEqual(
                apiToken.getBytes(StandardCharsets.UTF_8),
                providedToken.getBytes(StandardCharsets.UTF_8)
        );
    }
}