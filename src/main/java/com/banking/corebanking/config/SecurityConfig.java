package com.banking.corebanking.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuration Spring Security pour l'API Core Banking V2.
 *
 * <h2>Rôles</h2>
 * <ul>
 *   <li><b>ADMIN</b> — accès complet à toutes les routes.</li>
 *   <li><b>OPERATOR</b> — peut créer/consulter des comptes, consulter l'historique,
 *       effectuer des dépôts/retraits/virements ; ne peut pas modifier le statut d'un compte.</li>
 * </ul>
 *
 * <h2>Variables d'environnement requises</h2>
 * <pre>
 *   BANKING_ADMIN_USERNAME
 *   BANKING_ADMIN_PASSWORD
 *   BANKING_OPERATOR_USERNAME
 *   BANKING_OPERATOR_PASSWORD
 * </pre>
 *
 * <h2>Configuration IntelliJ (Run/Debug → Edit Configurations → Environment variables)</h2>
 * <pre>
 *   BANKING_ADMIN_USERNAME=admin;BANKING_ADMIN_PASSWORD=s3cr3t;
 *   BANKING_OPERATOR_USERNAME=operator;BANKING_OPERATOR_PASSWORD=op3r4t0r
 * </pre>
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Value("${BANKING_ADMIN_USERNAME:admin}")
    private String adminUsername;

    @Value("${BANKING_ADMIN_PASSWORD}")
    private String adminPassword;

    @Value("${BANKING_OPERATOR_USERNAME:operator}")
    private String operatorUsername;

    @Value("${BANKING_OPERATOR_PASSWORD}")
    private String operatorPassword;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder encoder) {
        UserDetails admin = User.builder()
                .username(adminUsername)
                .password(encoder.encode(adminPassword))
                .roles("ADMIN")
                .build();

        UserDetails operator = User.builder()
                .username(operatorUsername)
                .password(encoder.encode(operatorPassword))
                .roles("OPERATOR")
                .build();

        return new InMemoryUserDetailsManager(admin, operator);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .httpBasic(Customizer.withDefaults())
                .authorizeHttpRequests(auth -> auth
                        // Swagger / OpenAPI — accessible à tous les utilisateurs authentifiés
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**"
                        ).authenticated()

                        // Modification de statut — ADMIN uniquement
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/accounts/*/status").hasRole("ADMIN")

                        // Création de compte — ADMIN et OPERATOR
                        .requestMatchers(HttpMethod.POST, "/api/v1/accounts").hasAnyRole("ADMIN", "OPERATOR")

                        // Toutes les autres routes API — ADMIN et OPERATOR
                        .requestMatchers("/api/**").hasAnyRole("ADMIN", "OPERATOR")

                        // Tout le reste est refusé
                        .anyRequest().denyAll()
                );

        return http.build();
    }
}
