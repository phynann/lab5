package edu.itc.shop.config;

import java.net.URI;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain api(HttpSecurity http, tools.jackson.databind.ObjectMapper objectMapper) throws Exception {
        AuthenticationEntryPoint authenticationEntryPoint = (request, response, exception) -> {
            response.setHeader("WWW-Authenticate", "Basic realm=\"Realm\"");
            writeProblem(response, objectMapper, HttpStatus.UNAUTHORIZED, "Authentication required",
                    request.getRequestURI());
        };
        AccessDeniedHandler accessDeniedHandler = (request, response, exception) ->
                writeProblem(response, objectMapper, HttpStatus.FORBIDDEN, "Access denied",
                        request.getRequestURI());

        http.authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.GET, "/api/products/**").permitAll()
                .requestMatchers(HttpMethod.DELETE, "/api/products/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/orders/*/ship").hasRole("ADMIN")
                .requestMatchers("/api/**").authenticated()
                .anyRequest().denyAll())
            .httpBasic(Customizer.withDefaults())
            .formLogin(form -> form.disable())
            // CSRF is disabled because this stateless API accepts only Basic/Bearer credentials, not cookies.
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(exceptions -> exceptions
                    .authenticationEntryPoint(authenticationEntryPoint)
                    .accessDeniedHandler(accessDeniedHandler));
        return http.build();
    }

    @Bean
    UserDetailsService temporaryUsers() {
        return new InMemoryUserDetailsManager(
                User.withUsername("admin").password("{noop}Admin-pass-123").roles("ADMIN").build(),
                User.withUsername("alice").password("{noop}Alice-pass-123").roles("CUSTOMER").build(),
                User.withUsername("bob").password("{noop}Correct-Horse-9").roles("CUSTOMER").build());
    }

    private static void writeProblem(
            jakarta.servlet.http.HttpServletResponse response,
            tools.jackson.databind.ObjectMapper objectMapper,
            HttpStatus status,
            String detail,
            String path) throws java.io.IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setInstance(URI.create(path));
        objectMapper.writeValue(response.getOutputStream(), problem);
    }
}
