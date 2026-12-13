package com.fittrack.seed;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Component;

/**
 * At start-up, fills an empty database:
 * PERSONAL_SEED_PATH (your own numbers, never committed) wins; otherwise LOAD_SAMPLE_DATA=true loads the sample week.
 */
@Component
public class SeedRunner implements ApplicationRunner {

    private final SeedLoader loader;
    private final String personalSeedPath;
    private final boolean loadSample;

    public SeedRunner(SeedLoader loader,
                      @Value("${fittrack.personal-seed-path:}") String personalSeedPath,
                      @Value("${fittrack.load-sample-data:false}") boolean loadSample) {
        this.loader = loader;
        this.personalSeedPath = personalSeedPath;
        this.loadSample = loadSample;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!personalSeedPath.isBlank()) {
            FileSystemResource file = new FileSystemResource(personalSeedPath);
            if (!file.exists()) {
                throw new IllegalStateException("PERSONAL_SEED_PATH points to a missing file: " + personalSeedPath);
            }
            loader.loadIfEmpty(file);
        } else if (loadSample) {
            loader.loadIfEmpty(new ClassPathResource("sample-data.json"));
        }
    }
}
