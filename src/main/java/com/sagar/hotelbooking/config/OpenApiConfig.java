package com.sagar.hotelbooking.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI / Swagger UI setup.
 *
 * <p>springdoc scans the {@code @RestController}s and builds the API spec automatically; this
 * class only adds the title/description and declares how clients authenticate.
 * <ul>
 *   <li>UI:   {@code http://localhost:8080/swagger-ui.html}</li>
 *   <li>Spec: {@code http://localhost:8080/v3/api-docs}</li>
 * </ul>
 * Both paths are configured in {@code application-prod.yaml} and are publicly reachable
 * (see {@code SecurityConfig}).
 */
@Configuration
public class OpenApiConfig {

    /** Name under which the HTTP Basic security scheme is registered in the spec. */
    private static final String BASIC_AUTH = "basicAuth";

    /**
     * Builds the customised {@link OpenAPI} model that springdoc merges with the
     * auto-generated endpoint documentation.
     *
     * @return API metadata plus a global HTTP Basic security requirement
     */
    @Bean
    public OpenAPI hotelBookingOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Hotel Booking API")
                        .description("REST API for managing rooms, bookings and users")
                        .version("v1"))
                // Matches the HTTP Basic auth configured in SecurityConfig;
                // use the "Authorize" button in Swagger UI to log in.
                .components(new Components().addSecuritySchemes(BASIC_AUTH,
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("basic")))
                // Apply the scheme to every operation so Swagger UI sends the credentials.
                .addSecurityItem(new SecurityRequirement().addList(BASIC_AUTH));
    }
}
