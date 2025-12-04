package postlundhall.stugbokning2.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;


import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // Public endpoints
                        .requestMatchers(HttpMethod.POST, "/api/bookings").permitAll()
                        .requestMatchers("/api/cabins", "/api/cabins/**").permitAll()
                        .requestMatchers("/error", "/h2-console/**").permitAll()

                        // H2 console
                        .requestMatchers("/h2-console/**").permitAll()

                        // Admin endpoints
                        .requestMatchers("/api/bookings").hasRole("ADMIN")

                        // Login for remaining endpoints
                        .anyRequest().authenticated()
                )

                // API authentication
                .httpBasic(withDefaults())

                // Simple built-in login page
                .formLogin(form -> form
                        .defaultSuccessUrl("/api/cabins", true)
                        .permitAll()
                )

                // Setup for H2
                .csrf(csrf ->
                        csrf.ignoringRequestMatchers("/api/**", "/h2-console/**"))
                .headers(headers -> headers
                        .frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin)
                );

        return http.build();
    }
}
