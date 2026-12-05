package com.kioscopay.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.web.filter.ShallowEtagHeaderFilter;

import java.time.Clock;
import java.time.ZoneId;

import static org.springframework.data.web.config.EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO;

@Configuration
@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)
public class WebConfig {

    /** Reloj con la zona horaria de Lima; se inyecta en los servicios para poder probar fechas. */
    @Bean
    public Clock clock() {
        return Clock.system(ZoneId.of("America/Lima"));
    }

    /** Restricción REST "cacheable": ETag en las consultas del catálogo. */
    @Bean
    public FilterRegistrationBean<ShallowEtagHeaderFilter> etagFilter() {
        FilterRegistrationBean<ShallowEtagHeaderFilter> registro = new FilterRegistrationBean<>(new ShallowEtagHeaderFilter());
        registro.addUrlPatterns("/api/productos", "/api/productos/*", "/api/categorias", "/api/categorias/*");
        registro.setName("etagFilter");
        return registro;
    }

    /** Swagger UI con botón "Authorize" para pegar el token JWT. */
    @Bean
    public OpenAPI openApi() {
        String esquema = "bearerAuth";
        return new OpenAPI()
                .info(new Info().title("KioscoPay API").version("1.0.0")
                        .description("API REST del kiosco escolar con saldo prepago y control parental"))
                .addSecurityItem(new SecurityRequirement().addList(esquema))
                .components(new Components().addSecuritySchemes(esquema,
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")));
    }
}
