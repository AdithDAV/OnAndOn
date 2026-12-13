package com.onandon.day;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class PersonalStatsProviderTest {

    @Test
    void readsTheLocalFileWhenPresent(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("personal-stats.local.json");
        Files.writeString(file, """
                {"weightKg": 70, "heightCm": 170, "age": 28, "sex": "female", "goal": "MAINTAIN",
                 "proteinPerKg": 2.0, "fiberTarget": 25, "rangeMin": 0, "rangeMax": 200, "activeBurnDiscount": 0.1}""");
        PersonalStatsProvider provider = new PersonalStatsProvider(file.toString());
        assertThat(provider.isUsingLocalFile()).isTrue();
        assertThat(provider.get().goal()).isEqualTo(Goal.MAINTAIN);
        assertThat(provider.get().proteinTarget()).isEqualTo(140);
    }

    @Test
    void fallsBackToDefaultsWithoutAFile(@TempDir Path dir) {
        PersonalStatsProvider provider = new PersonalStatsProvider(dir.resolve("missing.json").toString());
        assertThat(provider.isUsingLocalFile()).isFalse();
        assertThat(provider.get()).isEqualTo(PersonalStats.defaults());
    }

    @Test
    void exampleFileMatchesTheRecord() throws Exception {
        PersonalStatsProvider provider = new PersonalStatsProvider("personal-stats.example.json");
        assertThat(provider.get()).isEqualTo(PersonalStats.defaults());
    }
}
