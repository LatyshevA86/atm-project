package ru.otus.atmservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import ru.otus.atmservice.constants.WebPathConstants;
import ru.otus.atmservice.security.AuthServiceAuthenticationProvider;

import static ru.otus.atmservice.constants.WebPathConstants.CSS_ALL;
import static ru.otus.atmservice.constants.WebPathConstants.LOGIN;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, AuthServiceAuthenticationProvider authProvider)
            throws Exception {
        AuthenticationManagerBuilder builder = http.getSharedObject(AuthenticationManagerBuilder.class);
        builder.authenticationProvider(authProvider);
        AuthenticationManager authenticationManager = builder.build();

        http.authenticationManager(authenticationManager)
                .authorizeHttpRequests(auth -> auth.requestMatchers(LOGIN, CSS_ALL)
                        .permitAll()
                        .anyRequest()
                        .authenticated())
                .formLogin(form ->
                        form.loginPage(LOGIN).defaultSuccessUrl(WebPathConstants.ROOT, true).permitAll())
                .logout(logout -> logout.logoutSuccessUrl(LOGIN + "?logout").permitAll());
        return http.build();
    }
}
