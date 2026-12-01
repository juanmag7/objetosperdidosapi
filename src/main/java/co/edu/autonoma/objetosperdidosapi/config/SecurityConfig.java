package co.edu.autonoma.objetosperdidosapi.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService usuarios(
            PasswordEncoder encoder,
            @Value("${DEMO_COMUNIDAD_PASSWORD}") String claveComunidad,
            @Value("${DEMO_SEGURIDAD_PASSWORD}") String claveSeguridad) {

        UserDetails comunidad = User.withUsername("comunidad")
                .password(encoder.encode(claveComunidad))
                .roles("USUARIO")
                .build();

        UserDetails seguridad = User.withUsername("seguridad")
                .password(encoder.encode(claveSeguridad))
                .roles("ADMIN")
                .build();

        return new InMemoryUserDetailsManager(comunidad, seguridad);
    }

    @Bean
    public SecurityFilterChain filtros(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth

                        // Consultas publicas
                        .requestMatchers("/error").permitAll()
                        .requestMatchers(HttpMethod.GET,
                                "/api/estado",
                                "/api/objetos",
                                "/api/objetos/*").permitAll()

                        // Operaciones administrativas
                        .requestMatchers(HttpMethod.PUT,
                                "/api/hallazgos/*").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.PATCH,
                                "/api/reclamaciones/*/decision",
                                "/api/hallazgos/*/entregar").hasRole("ADMIN")

                        // Operaciones de la comunidad
                        .requestMatchers(HttpMethod.POST,
                                "/api/reclamaciones").hasRole("USUARIO")

                        .requestMatchers(HttpMethod.DELETE,
                                "/api/reclamaciones/*").hasRole("USUARIO")

                        // Consulta de reclamaciones
                        .requestMatchers(HttpMethod.GET,
                                "/api/reclamaciones/*").authenticated()

                        // Bloquear rutas no autorizadas
                        .anyRequest().denyAll()
                )
                .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}
