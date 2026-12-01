package org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.config;

import jakarta.servlet.DispatcherType;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.security.JwtAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private static final String ADMIN = "ADMIN";
    private static final String STUDENT = "STUDENT";
    private static final String MODERATOR_MATERIJALI = "MODERATOR_ZA_MATERIJALE";
    private static final String MODERATOR_DOGADJAJI = "MODERATOR_ZA_DOGAĐAJE";

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public static PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .sessionManagement(manager -> manager.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(handling -> handling
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .authorizeHttpRequests(authorize -> authorize
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        .requestMatchers("/all/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/logout").permitAll()

                        .requestMatchers("/api/admin/**").hasRole(ADMIN)

                        .requestMatchers("/api/moderator/materials/students/**")
                            .hasAnyRole(MODERATOR_MATERIJALI, MODERATOR_DOGADJAJI)
                        .requestMatchers("/api/moderator/materials/**").hasRole(MODERATOR_MATERIJALI)
                        .requestMatchers("/api/moderator/events/**").hasRole(MODERATOR_DOGADJAJI)

                        .requestMatchers(HttpMethod.GET, "/api/events/*/comments/moderator").hasRole(MODERATOR_DOGADJAJI)
                        .requestMatchers("/api/events/**").hasRole(STUDENT)

                        .requestMatchers(HttpMethod.GET, "/api/materials/*/url").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/materials/*/comments")
                            .hasAnyRole(STUDENT, MODERATOR_MATERIJALI)
                        .requestMatchers(HttpMethod.DELETE, "/api/materials/*/delete-comment")
                            .hasAnyRole(STUDENT, MODERATOR_MATERIJALI)
                        .requestMatchers("/api/materials/**").hasRole(STUDENT)

                        .requestMatchers("/api/academic-calendar/**").hasAnyRole(STUDENT, ADMIN)

                        .requestMatchers(
                                "/api/advices/**",
                                "/api/notifications/**",
                                "/api/saved-materials/**",
                                "/api/tasks/**",
                                "/api/activity/**",
                                "/api/student-update"
                        ).hasRole(STUDENT)

                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
