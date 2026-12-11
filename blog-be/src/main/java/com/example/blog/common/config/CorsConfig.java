package com.example.blog.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Lets the browser frontend (served from a different origin) call the API.
 * <p>
 * Allowed origins come from {@code app.cors.allowed-origins} (comma separated), so they can be overridden per
 * environment, e.g. with the APP_CORS_ALLOWED_ORIGINS environment variable.
 * The whole configuration can be switched off with {@code app.cors.enabled=false}
 * (e.g. when an API gateway in front of the backend already handles CORS).
 */
@Configuration
@ConditionalOnProperty(
    name = "app.cors.enabled", 
    havingValue = "true", 
    matchIfMissing = true
)
public class CorsConfig implements WebMvcConfigurer {

    private final String[] allowedOrigins;

    public CorsConfig(@Value("${app.cors.allowed-origins}") String[] allowedOrigins) {
        this.allowedOrigins = allowedOrigins;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(allowedOrigins)
                .allowedMethods("GET", "POST", "OPTIONS")
                .allowedHeaders("Content-Type", "Accept")
                .maxAge(3600);
    }
}
