package dev.crcardoza.budget;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Locale;
import java.util.UUID;

public record Entry(UUID id, EntryType type, BigDecimal amount, String category, LocalDate date, String note) {
    public Entry {
        if (id == null || type == null || date == null) {
            throw new IllegalArgumentException("ID, type and date are required.");
        }
        if (amount == null || amount.signum() <= 0 || amount.compareTo(new BigDecimal("1000000000000")) > 0) {
            throw new IllegalArgumentException("Amount must be positive and at most 1000000000000 USD.");
        }
        if (amount.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Amount must have at most two decimal places.");
        }
        try {
            amount = amount.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("Amount must have at most two decimal places.");
        }
        category = category == null ? "" : category.strip().toLowerCase(Locale.ROOT);
        if (!category.matches("[\\p{L}\\p{N}][\\p{L}\\p{N} _-]{0,59}")) {
            throw new IllegalArgumentException("Category must be 1-60 letters, numbers, spaces, underscores or hyphens.");
        }
        note = note == null ? "" : note.strip();
        if (note.length() > 500 || note.chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Note must be at most 500 characters without control characters.");
        }
    }
}
