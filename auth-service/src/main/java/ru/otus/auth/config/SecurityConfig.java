package ru.otus.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import ru.otus.auth.config.properties.ApplicationProperties;

import static ru.otus.auth.constants.ApiPathConstants.AUTH_BASE;
import static ru.otus.auth.constants.ApiPathConstants.REGISTER;
import static ru.otus.auth.constants.ApiPathConstants.TOKEN;
import static ru.otus.auth.constants.OpenApiPathConstants.API_DOCS_ALL;
import static ru.otus.auth.constants.OpenApiPathConstants.SWAGGER_UI_ALL;
import static ru.otus.auth.constants.OpenApiPathConstants.SWAGGER_UI_HTML;
import static ru.otus.auth.constants.WebPathConstants.API_ALL;
import static ru.otus.auth.constants.WebPathConstants.CSS_ALL;
import static ru.otus.auth.constants.WebPathConstants.LOGIN;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    @Order(1)
    public SecurityFilterChain apiSecurityFilterChain(HttpSecurity http) throws Exception {
        http.securityMatcher(API_ALL)
            .csrf(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(auth -> auth.requestMatchers(
                    AUTH_BASE + REGISTER,
                    AUTH_BASE + TOKEN)
                .permitAll()
                .anyRequest()
                .authenticated())
            .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain formSecurityFilterChain(HttpSecurity http, ApplicationProperties properties)
        throws Exception {
        String atmUrl = properties.integration().atm().baseUrl();
        SavedRequestAwareAuthenticationSuccessHandler successHandler =
            new SavedRequestAwareAuthenticationSuccessHandler();
        successHandler.setDefaultTargetUrl(atmUrl);
        successHandler.setAlwaysUseDefaultTargetUrl(true);

        http.authorizeHttpRequests(auth -> auth.requestMatchers(
                    LOGIN,
                    REGISTER,
                    CSS_ALL,
                    API_DOCS_ALL,
                    SWAGGER_UI_ALL,
                    SWAGGER_UI_HTML)
                .permitAll()
                .anyRequest()
                .authenticated())
            .formLogin(form -> form.loginPage(LOGIN)
                .loginProcessingUrl(LOGIN)
                .successHandler(successHandler)
                .permitAll())
            .logout(logout -> logout.logoutSuccessUrl(LOGIN + "?logout").permitAll())
            .csrf(Customizer.withDefaults());
        return http.build();
    }
}
