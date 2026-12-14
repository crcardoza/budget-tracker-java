package dev.crcardoza.budget;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.nio.file.Files;
import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class LedgerTest {
    @TempDir Path directory;

    @Test void validatesMoneyAndNormalizesCategory() {
        var entry = new Entry(UUID.randomUUID(), EntryType.EXPENSE, new BigDecimal("12.30"), " Food ", LocalDate.of(2026, 12, 1), "Lunch");
        assertEquals("food", entry.category());
        assertEquals(new BigDecimal("12.30"), entry.amount());
        for (String amount : new String[]{"0", "-1", "1.001", "1000000000001", "1E-999999999"}) {
            assertThrows(IllegalArgumentException.class, () -> new Entry(UUID.randomUUID(), EntryType.EXPENSE, new BigDecimal(amount), "food", LocalDate.now(), ""));
        }
        assertThrows(IllegalArgumentException.class, () -> new Entry(UUID.randomUUID(), EntryType.INCOME, BigDecimal.ONE, "", LocalDate.now(), ""));
        assertThrows(IllegalArgumentException.class, () -> new Entry(UUID.randomUUID(), EntryType.INCOME, BigDecimal.ONE, "salary", LocalDate.now(), "\u001b[31m"));
    }

    @Test void recordsFiltersSummarizesAndDeletesAcrossReloads() throws Exception {
        Path file = directory.resolve("ledger.json");
        UUID foodId;
        try (var repository = new JsonLedgerRepository(file)) {
            var ledger = new Ledger(repository);
            ledger.add(EntryType.INCOME, new BigDecimal("1500.00"), "salary", LocalDate.of(2026, 12, 1), "Pay");
            foodId = ledger.add(EntryType.EXPENSE, new BigDecimal("25.10"), "Food", LocalDate.of(2026, 12, 2), "Meal").id();
            ledger.add(EntryType.EXPENSE, new BigDecimal("10.20"), "food", LocalDate.of(2026, 12, 3), "Coffee");
            ledger.add(EntryType.EXPENSE, new BigDecimal("99"), "other", LocalDate.of(2026, 11, 1), "Older");
            var summary = ledger.summary(YearMonth.of(2026, 12));
            assertEquals(new BigDecimal("1500.00"), summary.income());
            assertEquals(new BigDecimal("35.30"), summary.expenses());
            assertEquals(new BigDecimal("1464.70"), summary.balance());
            assertEquals(new BigDecimal("35.30"), summary.expensesByCategory().get("food"));
            assertEquals(2, ledger.list(YearMonth.of(2026, 12), EntryType.EXPENSE, "FOOD").size());
        }
        try (var repository = new JsonLedgerRepository(file)) {
            var ledger = new Ledger(repository);
            assertEquals(4, ledger.list(null, null, null).size());
            assertTrue(ledger.delete(foodId));
            assertFalse(ledger.delete(foodId));
            assertEquals(3, ledger.list(null, null, null).size());
        }
    }

    @Test void demoDoesNotMixWithExistingData() throws Exception {
        try (var repository = new JsonLedgerRepository(directory.resolve("ledger.json"))) {
            var ledger = new Ledger(repository);
            ledger.seedDemo(YearMonth.of(2026, 12));
            assertEquals(3, ledger.list(null, null, null).size());
            assertThrows(IllegalArgumentException.class, () -> ledger.seedDemo(YearMonth.of(2026, 12)));
        }
    }

    @Test void failedStorageDoesNotChangeTheInMemoryLedger() throws Exception {
        Path file = directory.resolve("ledger.json");
        try (var repository = new JsonLedgerRepository(file)) {
            var ledger = new Ledger(repository);
            Files.createDirectory(file);
            assertThrows(IOException.class, () -> ledger.add(EntryType.INCOME, BigDecimal.ONE, "salary", LocalDate.now(), ""));
            assertTrue(ledger.list(null, null, null).isEmpty());
            assertEquals(new BigDecimal("0.00"), ledger.summary(YearMonth.of(2026, 12)).balance());
        }
    }
}
