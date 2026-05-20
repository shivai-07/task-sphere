package com.shashank.example.tasksphere.taskservice.security;

import com.shashank.example.tasksphere.commonutility.security.config.CommonSecurityConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

   private final CommonSecurityConfig commonSecurityConfig;


    @Bean
    public SecurityFilterChain  securityFilterChain(HttpSecurity http) throws Exception {
        commonSecurityConfig.applyCommonSecurity(http);

        // Authorization rules
        http
                .authorizeHttpRequests(auth -> auth
                .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                .requestMatchers("/api/tasks/**").authenticated()
                .anyRequest().permitAll()
        );

        return http.build();
    }


}
