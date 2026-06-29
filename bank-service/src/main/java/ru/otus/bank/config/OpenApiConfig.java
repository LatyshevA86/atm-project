package ru.otus.bank.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

import static ru.otus.bank.constants.HttpHeaderConstants.INTERNAL_TOKEN;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Bank Service API",
                description = "Внутренний банковский API: счета, списание и зачисление. "
                        + "Доступ только с заголовком X-Internal-Token.",
                version = "1.0.0"),
        security = @SecurityRequirement(name = OpenApiConfig.INTERNAL_TOKEN_SCHEME))
@SecurityScheme(
        name = OpenApiConfig.INTERNAL_TOKEN_SCHEME,
        type = SecuritySchemeType.APIKEY,
        in = SecuritySchemeIn.HEADER,
        paramName = INTERNAL_TOKEN,
        description = "Внутренний токен для межсервисных вызовов")
public class OpenApiConfig {

    public static final String INTERNAL_TOKEN_SCHEME = "internalToken";
}
