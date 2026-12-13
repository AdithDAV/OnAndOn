package com.fittrack.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import javax.sql.DataSource;

/** Hosted database (Neon). Turned on with SPRING_PROFILES_ACTIVE=postgres; local runs and tests use H2. */
@Configuration
@Profile("postgres")
public class PostgresConfig {

    @Bean
    public DataSource dataSource(@Value("${DATABASE_URL:}") String databaseUrl,
                                 @Value("${DATABASE_USERNAME:}") String username,
                                 @Value("${DATABASE_PASSWORD:}") String password) {
        DatabaseUrl db = DatabaseUrl.parse(databaseUrl);
        HikariDataSource ds = new HikariDataSource();
        ds.setDriverClassName("org.postgresql.Driver");
        ds.setJdbcUrl(db.jdbcUrl());
        ds.setUsername(db.username() != null ? db.username() : username);
        ds.setPassword(db.password() != null ? db.password() : password);
        // Neon's free tier sleeps when idle and allows few connections, so keep the pool small and short-lived.
        ds.setMaximumPoolSize(3);
        ds.setMinimumIdle(0);
        ds.setIdleTimeout(60_000);
        ds.setMaxLifetime(300_000);
        ds.setConnectionTimeout(30_000);
        return ds;
    }
}
