package com.fittrack.config;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

/**
 * Accepts the connection string Neon (or Render) shows, e.g. postgresql://user:pass@host/db?sslmode=require,
 * and turns it into the JDBC URL, user name and password that Spring needs. A jdbc: URL is kept as it is.
 */
public record DatabaseUrl(String jdbcUrl, String username, String password) {

    public static DatabaseUrl parse(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalStateException("DATABASE_URL is not set. Paste the connection string from Neon.");
        }
        String value = raw.trim();
        if (value.startsWith("jdbc:")) {
            return new DatabaseUrl(value, null, null);
        }
        if (!value.startsWith("postgres://") && !value.startsWith("postgresql://")) {
            throw new IllegalStateException("DATABASE_URL must start with postgresql://, postgres:// or jdbc:");
        }
        URI uri = URI.create(value);
        String username = null;
        String password = null;
        if (uri.getRawUserInfo() != null) {
            String[] parts = uri.getRawUserInfo().split(":", 2);
            username = decode(parts[0]);
            password = parts.length > 1 ? decode(parts[1]) : null;
        }
        String port = uri.getPort() > 0 ? ":" + uri.getPort() : "";
        String query = uri.getRawQuery();
        if (query == null || !query.contains("sslmode=")) {
            query = (query == null || query.isEmpty() ? "" : query + "&") + "sslmode=require";
        }
        String jdbcUrl = "jdbc:postgresql://" + uri.getHost() + port + uri.getRawPath() + "?" + query;
        return new DatabaseUrl(jdbcUrl, username, password);
    }

    private static String decode(String s) {
        return URLDecoder.decode(s, StandardCharsets.UTF_8);
    }

    @Override
    public String toString() {
        return "DatabaseUrl[" + jdbcUrl + ", user=" + username + "]";
    }
}
