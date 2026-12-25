package com.kshrd.admsfileservice.employeemanage.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Accepts Render's postgres:// URL and forces SSL + a PostgreSQL dialect
 * so Hibernate 7 can start when JDBC metadata is unavailable.
 */
public class RenderDatasourceEnvironmentPostProcessor implements EnvironmentPostProcessor {
    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String raw = first(environment, "SPRING_DATASOURCE_URL", "spring.datasource.url", "DATABASE_URL");
        if (raw == null || raw.isBlank() || raw.contains("localhost")) {
            applyDialect(environment, Map.of());
            return;
        }

        Map<String, Object> props = new LinkedHashMap<>();
        String jdbc = raw.trim();

        if (jdbc.startsWith("postgres://") || jdbc.startsWith("postgresql://")) {
            URI uri = URI.create(jdbc.replaceFirst("^postgres(ql)?://", "http://"));
            String userInfo = uri.getUserInfo();
            if (userInfo != null && !userInfo.isBlank()) {
                int colon = userInfo.indexOf(':');
                props.put("spring.datasource.username", colon < 0 ? userInfo : userInfo.substring(0, colon));
                props.put("spring.datasource.password", colon < 0 ? "" : userInfo.substring(colon + 1));
            }
            int port = uri.getPort() > 0 ? uri.getPort() : 5432;
            String path = uri.getPath() == null || uri.getPath().isBlank() ? "" : uri.getPath();
            jdbc = "jdbc:postgresql://" + uri.getHost() + ":" + port + path;
        } else if (jdbc.startsWith("postgresql://")) {
            jdbc = "jdbc:" + jdbc;
        } else if (!jdbc.startsWith("jdbc:")) {
            jdbc = "jdbc:" + jdbc;
        }

        if ((jdbc.contains("render.com") || jdbc.contains("dpg-")) && !jdbc.contains("sslmode=")) {
            jdbc += (jdbc.contains("?") ? "&" : "?") + "sslmode=require";
        }

        props.put("spring.datasource.url", jdbc);
        applyDialect(environment, props);
    }

    private void applyDialect(ConfigurableEnvironment environment, Map<String, Object> props) {
        Map<String, Object> merged = new LinkedHashMap<>(props);
        merged.put("spring.jpa.database-platform", "org.hibernate.dialect.PostgreSQLDialect");
        merged.put("spring.jpa.properties.hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
        merged.put("spring.jpa.properties.hibernate.boot.allow_jdbc_metadata_access", "false");
        environment.getPropertySources().addFirst(new MapPropertySource("renderDatasource", merged));
    }

    private String first(ConfigurableEnvironment environment, String... keys) {
        for (String key : keys) {
            String value = environment.getProperty(key);
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }
}
