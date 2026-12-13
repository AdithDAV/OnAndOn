package com.onandon;

import com.onandon.config.DatabaseUrl;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DatabaseUrlTest {

    @Test
    void turnsNeonsConnectionStringIntoJdbcSettings() {
        DatabaseUrl db = DatabaseUrl.parse(
                "postgresql://app_user:s3cr%40t@ep-cool-name-123456.us-east-2.aws.neon.tech/neondb?sslmode=require&channel_binding=require");

        assertThat(db.jdbcUrl()).isEqualTo(
                "jdbc:postgresql://ep-cool-name-123456.us-east-2.aws.neon.tech/neondb?sslmode=require&channel_binding=require");
        assertThat(db.username()).isEqualTo("app_user");
        assertThat(db.password()).isEqualTo("s3cr@t");
    }

    @Test
    void addsSslWhenTheStringLeavesItOut() {
        DatabaseUrl db = DatabaseUrl.parse("postgres://u:p@db.example.com:5433/fit");

        assertThat(db.jdbcUrl()).isEqualTo("jdbc:postgresql://db.example.com:5433/fit?sslmode=require");
    }

    @Test
    void keepsAJdbcUrlAsItIs() {
        DatabaseUrl db = DatabaseUrl.parse("jdbc:postgresql://host/db?sslmode=require");

        assertThat(db.jdbcUrl()).isEqualTo("jdbc:postgresql://host/db?sslmode=require");
        assertThat(db.username()).isNull();
    }

    @Test
    void explainsAMissingUrl() {
        assertThatThrownBy(() -> DatabaseUrl.parse(" "))
                .hasMessageContaining("DATABASE_URL");
    }
}
