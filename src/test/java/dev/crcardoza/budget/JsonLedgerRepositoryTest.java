package dev.crcardoza.budget;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class JsonLedgerRepositoryTest {
    @TempDir Path directory;

    @Test void savesUnicodeAndQuotesWithoutLosingPrecision() throws Exception {
        Path file = directory.resolve("nested/ledger.json");
        var entry = new Entry(UUID.randomUUID(), EntryType.EXPENSE, new BigDecimal("1.23"), "café", LocalDate.of(2026, 12, 1), "A \"quoted\" café, in NC");
        try (var repository = new JsonLedgerRepository(file)) {
            assertEquals(List.of(), repository.load());
            repository.save(List.of(entry));
            assertEquals(List.of(entry), repository.load());
        }
        assertTrue(Files.readString(file).contains("1.23"));
    }

    @Test void rejectsMalformedFileWithoutOverwritingIt() throws Exception {
        Path file = directory.resolve("ledger.json");
        Files.writeString(file, "{broken}");
        try (var repository = new JsonLedgerRepository(file)) {
            assertThrows(IOException.class, repository::load);
        }
        assertEquals("{broken}", Files.readString(file));
    }

    @Test void rejectsUnknownFormatAndDuplicateIdentifiers() throws Exception {
        Path file = directory.resolve("ledger.json");
        Files.writeString(file, "{\"schemaVersion\":2,\"entries\":[]}");
        try (var repository = new JsonLedgerRepository(file)) {
            assertThrows(IOException.class, repository::load);
            var entry = new Entry(UUID.randomUUID(), EntryType.INCOME, BigDecimal.ONE, "salary", LocalDate.now(), "");
            assertThrows(IOException.class, () -> repository.save(List.of(entry, entry)));
        }
    }

    @Test void allowsOnlyOneWriterAndReleasesLockOnClose() throws Exception {
        Path file = directory.resolve("ledger.json");
        try (var first = new JsonLedgerRepository(file)) {
            assertThrows(IOException.class, () -> new JsonLedgerRepository(file));
        }
        try (var second = new JsonLedgerRepository(file)) {
            assertEquals(List.of(), second.load());
        }
    }

    @Test void rejectsInvalidStoredDatesAndTrailingContentAsStorageErrors() throws Exception {
        Path file = directory.resolve("ledger.json");
        String data = "{\"schemaVersion\":1,\"entries\":[{\"id\":\"" + UUID.randomUUID() + "\",\"type\":\"INCOME\",\"amount\":\"1.00\",\"category\":\"salary\",\"date\":\"2026-02-30\",\"note\":\"\"}]}";
        Files.writeString(file, data);
        try (var repository = new JsonLedgerRepository(file)) {
            assertThrows(IOException.class, repository::load);
        }
        Files.writeString(file, "{\"schemaVersion\":1,\"entries\":[]} {}");
        try (var repository = new JsonLedgerRepository(file)) {
            assertThrows(IOException.class, repository::load);
        }
    }
}
