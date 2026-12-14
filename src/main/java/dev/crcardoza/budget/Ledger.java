package dev.crcardoza.budget;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.UUID;

public final class Ledger {
    private final JsonLedgerRepository repository;
    private List<Entry> entries;

    public Ledger(JsonLedgerRepository repository) throws IOException {
        this.repository = repository;
        this.entries = repository.load();
    }

    public Entry add(EntryType type, BigDecimal amount, String category, LocalDate date, String note) throws IOException {
        var entry = new Entry(UUID.randomUUID(), type, amount, category, date, note);
        var updated = new ArrayList<>(entries);
        updated.add(entry);
        persist(updated);
        return entry;
    }

    public List<Entry> list(YearMonth month, EntryType type, String category) {
        String normalized = category == null ? null : category.strip().toLowerCase(Locale.ROOT);
        return entries.stream()
                .filter(entry -> month == null || YearMonth.from(entry.date()).equals(month))
                .filter(entry -> type == null || entry.type() == type)
                .filter(entry -> normalized == null || entry.category().equals(normalized))
                .sorted(Comparator.comparing(Entry::date).reversed().thenComparing(Entry::id))
                .toList();
    }

    public boolean delete(UUID id) throws IOException {
        var updated = new ArrayList<>(entries);
        if (!updated.removeIf(entry -> entry.id().equals(id))) {
            return false;
        }
        persist(updated);
        return true;
    }

    public Summary summary(YearMonth month) {
        BigDecimal income = new BigDecimal("0.00");
        BigDecimal expenses = new BigDecimal("0.00");
        var categories = new TreeMap<String, BigDecimal>();
        for (Entry entry : list(month, null, null)) {
            if (entry.type() == EntryType.INCOME) {
                income = income.add(entry.amount());
            } else {
                expenses = expenses.add(entry.amount());
                categories.merge(entry.category(), entry.amount(), BigDecimal::add);
            }
        }
        return new Summary(income, expenses, categories);
    }

    public void seedDemo(YearMonth month) throws IOException {
        if (!entries.isEmpty()) {
            throw new IllegalArgumentException("Demo requires an empty ledger. Use --data with a new file.");
        }
        List<Entry> demo = List.of(
                new Entry(UUID.randomUUID(), EntryType.INCOME, new BigDecimal("2500.00"), "salary", month.atDay(1), "Synthetic salary"),
                new Entry(UUID.randomUUID(), EntryType.EXPENSE, new BigDecimal("800.00"), "rent", month.atDay(2), "Synthetic rent"),
                new Entry(UUID.randomUUID(), EntryType.EXPENSE, new BigDecimal("125.50"), "food", month.atDay(3), "Synthetic groceries"));
        persist(demo);
    }

    private void persist(List<Entry> updated) throws IOException {
        repository.save(updated);
        entries = List.copyOf(updated);
    }

    public record Summary(BigDecimal income, BigDecimal expenses, SortedMap<String, BigDecimal> expensesByCategory) {
        public Summary {
            expensesByCategory = Collections.unmodifiableSortedMap(new TreeMap<>(expensesByCategory));
        }

        public BigDecimal balance() {
            return income.subtract(expenses);
        }
    }
}
