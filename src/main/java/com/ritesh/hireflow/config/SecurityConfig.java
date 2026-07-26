package com.ritesh.hireflow.config;

import com.ritesh.hireflow.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .httpBasic(httpBasic -> httpBasic.disable())
                .formLogin(form -> form.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/auth/**").permitAll()
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/swagger-ui.html"
                        ).permitAll()
                        .requestMatchers(HttpMethod.POST,"/jobs").hasRole("HR")
                        .requestMatchers(HttpMethod.PUT,"/jobs/**").hasRole("HR")
                        .requestMatchers(HttpMethod.DELETE,"/jobs/**").hasRole("HR")
                        .requestMatchers(HttpMethod.GET,"/applications/job/*").hasRole("HR")
                        .requestMatchers(HttpMethod.POST,"/interviews/schedule").hasRole("HR")
                        .requestMatchers(HttpMethod.GET, "/interviews").hasRole("HR")
                        .requestMatchers(HttpMethod.PUT,"/applications/*/status").hasRole("HR")
                        .requestMatchers(HttpMethod.PUT, "/interviews/**").hasRole("HR")
                        .requestMatchers(HttpMethod.GET,"/dashboard/**").hasRole("HR")
                        .requestMatchers(HttpMethod.GET, "/api/resume/download/*").hasRole("HR")
                        .requestMatchers(HttpMethod.POST,"/applications/**").hasRole("CANDIDATE")
                        .requestMatchers(HttpMethod.POST, "/api/resume/upload").hasRole("CANDIDATE")
                        .requestMatchers(HttpMethod.GET,"/applications/my").hasRole("CANDIDATE")
                        .requestMatchers(HttpMethod.GET, "/interviews/my").hasRole("CANDIDATE")
                        .requestMatchers(HttpMethod.GET, "/api/resume/my").hasRole("CANDIDATE")
                        .requestMatchers(HttpMethod.GET, "/jobs/**").permitAll()
                        .anyRequest().authenticated())
                .addFilterBefore(jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
