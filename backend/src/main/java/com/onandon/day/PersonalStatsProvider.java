package com.onandon.day;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Reads personal stats from a local file that is never committed (see .gitignore).
 * Falls back to neutral defaults so the app and tests run without it.
 */
@Component
public class PersonalStatsProvider {

    private static final Logger log = LoggerFactory.getLogger(PersonalStatsProvider.class);
    private final Path file;
    private final ObjectMapper mapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    public PersonalStatsProvider(@Value("${onandon.personal-stats-file:personal-stats.local.json}") String file) {
        this.file = Path.of(file);
    }

    public PersonalStats get() {
        if (!Files.exists(file)) {
            return PersonalStats.defaults();
        }
        try {
            return mapper.readValue(file.toFile(), PersonalStats.class);
        } catch (IOException e) {
            log.warn("Could not read {}: {}", file.toAbsolutePath(), e.getMessage());
            throw new UncheckedIOException(e);
        }
    }

    public boolean isUsingLocalFile() {
        return Files.exists(file);
    }
}
