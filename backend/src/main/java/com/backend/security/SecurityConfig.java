package com.backend.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.backend.service.UtenteDetailsService;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                // 1. Disabilita CSRF per permettere chiamate POST (come login e register) via fetch/axios
                .csrf(csrf -> csrf.disable())
                
                // 2. Abilita CORS per permettere a Vue di comunicare con Spring Boot
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                
                // 3. Regole di autorizzazione rotte — TEMPORANEAMENTE APERTO (nessuna autenticazione richiesta)
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()
                        // .requestMatchers("/api/auth/register", "/api/auth/login", "/api/test/**").permitAll()
                        // .anyRequest().authenticated()
                )
                
                // 4. Configura il login per Vue.js (Risposte JSON invece di Redirect HTML)
                .formLogin(form -> form
                        .loginProcessingUrl("/api/auth/login") // L'endpoint a cui Vue farà la POST
                        .successHandler((request, response, authentication) -> {
                            response.setStatus(200);
                            response.setContentType("application/json");
                            response.getWriter().write("{\"message\": \"Login effettuato con successo\"}");
                        })
                        .failureHandler((request, response, exception) -> {
                            response.setStatus(401);
                            response.setContentType("application/json");
                            response.getWriter().write("{\"error\": \"Credenziali non valide\"}");
                        })
                        .permitAll()
                )
                
                // 5. Configura il logout per Vue.js
                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .logoutSuccessHandler((request, response, authentication) -> {
                            response.setStatus(200);
                            response.setContentType("application/json");
                            response.getWriter().write("{\"message\": \"Logout effettuato\"}");
                        })
                )
                .build();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider(UtenteDetailsService userDetailsService, PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    // Configurazione CORS globale per Spring Security
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // Sostituisci con la porta esatta in cui gira il tuo frontend Vue.js
        configuration.setAllowedOrigins(List.of("http://localhost:5173")); 
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        // Fondamentale: permette al browser di salvare e inviare i cookie di sessione generati da Spring
        configuration.setAllowCredentials(true); 
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}