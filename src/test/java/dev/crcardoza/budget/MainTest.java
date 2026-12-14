package dev.crcardoza.budget;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Files;
import static org.junit.jupiter.api.Assertions.*;

class MainTest {
    @TempDir Path directory;

    @Test void fullCommandWorkflowAndValidation() {
        var added = call("add", "--type", "income", "--amount", "100.00", "--category", "salary", "--date", "2026-12-01", "--note", "Demo");
        assertEquals(0, added.code());
        var list = call("list", "--month", "2026-12");
        assertEquals(0, list.code());
        assertTrue(list.out().contains("USD 100.00"));
        var summary = call("summary", "--month", "2026-12");
        assertTrue(summary.out().contains("Balance: USD 100.00"));
        String id = added.out().trim().substring("Added ".length());
        assertEquals(0, call("delete", "--id", id).code());
        assertEquals(2, call("delete", "--id", id).code());
        assertEquals(2, call("add", "--type", "expense", "--amount", "-1", "--category", "food").code());
        assertEquals(2, call("add", "--type", "expense", "--amount", "1", "--amount", "2", "--category", "food").code());
        assertEquals(2, call("list", "--unknown", "value").code());
        assertEquals(2, call("summary", "--month", "2026-13").code());
        assertEquals(2, call("add", "--type", "income", "--amount", "1", "--category", "food", "--date", "2026-02-30").code());
        assertEquals(2, call("destroy").code());
    }

    @Test void helpWorksWithoutOpeningStorage() {
        assertEquals(0, call("help").code());
        assertTrue(call("help").out().contains("Commands:"));
        assertFalse(Files.exists(directory.resolve("ledger.json.lock")));
    }

    @Test void corruptStorageReturnsStorageExitWithoutReplacingFile() throws Exception {
        Path file = directory.resolve("ledger.json");
        Files.writeString(file, "{broken}");
        var result = call("summary", "--month", "2026-12");
        assertEquals(3, result.code());
        assertTrue(result.err().contains("Storage error:"));
        assertEquals("{broken}", Files.readString(file));
    }

    private Result call(String... command) {
        String[] args = new String[command.length + 2];
        args[0] = "--data"; args[1] = directory.resolve("ledger.json").toString();
        System.arraycopy(command, 0, args, 2, command.length);
        var out = new ByteArrayOutputStream();
        var err = new ByteArrayOutputStream();
        int code = Main.run(args, new PrintStream(out, true, StandardCharsets.UTF_8), new PrintStream(err, true, StandardCharsets.UTF_8));
        return new Result(code, out.toString(StandardCharsets.UTF_8), err.toString(StandardCharsets.UTF_8));
    }

    private record Result(int code, String out, String err) {}
}
