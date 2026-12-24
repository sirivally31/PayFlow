package com.example.payflow.Config;

import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.env.Environment;

import javax.sql.DataSource;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

@Configuration(proxyBeanMethods = false)
public class DatabaseConfig {

    @Bean
    @Primary
    public DataSource dataSource(Environment environment) {
        String configuredUrl = environment.getProperty("spring.datasource.url");
        JdbcConnection connection = parseConnection(configuredUrl);
        String username = firstNonBlank(
                environment.getProperty("spring.datasource.username"),
                connection.username(),
                "sa");
        String password = firstNonBlank(
                environment.getProperty("spring.datasource.password"),
                connection.password(),
                "");

        return DataSourceBuilder.create()
                .url(connection.jdbcUrl())
                .username(username)
                .password(password)
                .build();
    }

    private JdbcConnection parseConnection(String configuredUrl) {
        String url = configuredUrl == null || configuredUrl.isBlank()
                ? "jdbc:h2:mem:payflowdb"
                : configuredUrl;

        if (!url.startsWith("postgres://") && !url.startsWith("postgresql://")) {
            return new JdbcConnection(url, null, null);
        }

        URI uri = URI.create(url);
        String userInfo = uri.getRawUserInfo();
        String username = null;
        String password = null;
        if (userInfo != null) {
            String[] credentials = userInfo.split(":", 2);
            username = decode(credentials[0]);
            if (credentials.length == 2) {
                password = decode(credentials[1]);
            }
        }

        String port = uri.getPort() == -1 ? "" : ":" + uri.getPort();
        String query = uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery();
        String jdbcUrl = "jdbc:postgresql://" + uri.getHost() + port + uri.getRawPath() + query;
        return new JdbcConnection(jdbcUrl, username, password);
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return "";
    }

    private String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    private record JdbcConnection(String jdbcUrl, String username, String password) {
    }
}
