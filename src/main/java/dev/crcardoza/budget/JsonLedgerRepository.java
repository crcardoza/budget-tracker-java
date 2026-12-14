package dev.crcardoza.budget;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.StreamReadFeature;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.DateTimeException;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

public final class JsonLedgerRepository implements AutoCloseable {
    private static final long MAX_FILE_BYTES = 20 * 1024 * 1024;
    private static final int MAX_ENTRIES = 100000;
    private final Path file;
    private final FileChannel lockChannel;
    private final FileLock lock;
    private final ObjectMapper mapper = new ObjectMapper(JsonFactory.builder()
            .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION).build())
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);

    public JsonLedgerRepository(Path file) throws IOException {
        this.file = file.toAbsolutePath().normalize();
        Files.createDirectories(this.file.getParent());
        var channel = FileChannel.open(this.file.resolveSibling(this.file.getFileName() + ".lock"),
                StandardOpenOption.CREATE, StandardOpenOption.WRITE);
        FileLock acquired;
        try {
            acquired = channel.tryLock();
            if (acquired == null) {
                throw new IOException("Another process is using this ledger. Try again after it finishes.");
            }
        } catch (OverlappingFileLockException exception) {
            channel.close();
            throw new IOException("Another process is using this ledger. Try again after it finishes.");
        } catch (IOException | RuntimeException exception) {
            channel.close();
            throw exception;
        }
        this.lockChannel = channel;
        this.lock = acquired;
    }

    public List<Entry> load() throws IOException {
        if (!Files.exists(file)) {
            return List.of();
        }
        if (Files.size(file) > MAX_FILE_BYTES) {
            throw new IOException("Ledger exceeds the 20 MiB file limit.");
        }
        try {
            LedgerFile stored = mapper.readValue(file.toFile(), LedgerFile.class);
            if (stored == null || stored.schemaVersion() != 1 || stored.entries() == null) {
                throw new IOException("Unsupported or incomplete ledger format.");
            }
            List<Entry> entries = stored.entries().stream().map(StoredEntry::toEntry).toList();
            validateEntries(entries);
            return entries;
        } catch (IllegalArgumentException | NullPointerException | DateTimeException exception) {
            throw new IOException("Ledger contains invalid entries. The file was not changed.", exception);
        }
    }

    public void save(List<Entry> entries) throws IOException {
        validateEntries(entries);
        Path temporary = Files.createTempFile(file.getParent(), ".ledger-", ".tmp");
        try {
            var stored = new LedgerFile(1, entries.stream().map(StoredEntry::fromEntry).toList());
            mapper.writerWithDefaultPrettyPrinter().writeValue(temporary.toFile(), stored);
            if (Files.size(temporary) > MAX_FILE_BYTES) {
                throw new IOException("Ledger exceeds the 20 MiB file limit.");
            }
            try (var channel = FileChannel.open(temporary, StandardOpenOption.WRITE)) {
                channel.force(true);
            }
            Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private void validateEntries(List<Entry> entries) throws IOException {
        if (entries == null || entries.size() > MAX_ENTRIES) {
            throw new IOException("Ledger must contain at most 100000 entries.");
        }
        var identifiers = new HashSet<UUID>();
        for (Entry entry : entries) {
            if (entry == null || !identifiers.add(entry.id())) {
                throw new IOException("Ledger contains missing or duplicate entry identifiers.");
            }
        }
    }

    @Override public void close() throws IOException {
        try {
            lock.release();
        } finally {
            lockChannel.close();
        }
    }

    private record LedgerFile(int schemaVersion, List<StoredEntry> entries) {}

    private record StoredEntry(String id, String type, String amount, String category, String date, String note) {
        static StoredEntry fromEntry(Entry entry) {
            return new StoredEntry(entry.id().toString(), entry.type().name(), entry.amount().toPlainString(),
                    entry.category(), entry.date().toString(), entry.note());
        }

        Entry toEntry() {
            return new Entry(UUID.fromString(id), EntryType.valueOf(type), new BigDecimal(amount),
                    category, LocalDate.parse(date), note);
        }
    }
}
