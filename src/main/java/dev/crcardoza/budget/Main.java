package dev.crcardoza.budget;

import java.io.IOException;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class Main {
    private static final Map<String, Set<String>> OPTIONS = Map.of(
            "add", Set.of("type", "amount", "category", "date", "note"),
            "list", Set.of("month", "type", "category"),
            "summary", Set.of("month"),
            "delete", Set.of("id"),
            "demo", Set.of("month"),
            "help", Set.of());

    private Main() {}

    public static void main(String[] args) {
        int status = run(args, System.out, System.err);
        if (status != 0) {
            System.exit(status);
        }
    }

    public static int run(String[] args, PrintStream out, PrintStream err) {
        try {
            Parsed parsed = parse(args);
            if (parsed.command().equals("help")) {
                printHelp(out);
                return 0;
            }
            try (var repository = new JsonLedgerRepository(parsed.file())) {
                execute(parsed, new Ledger(repository), out);
            }
            return 0;
        } catch (DateTimeParseException exception) {
            err.println("Error: use a valid date YYYY-MM-DD or month YYYY-MM.");
            return 2;
        } catch (IllegalArgumentException exception) {
            err.println("Error: " + exception.getMessage());
            return 2;
        } catch (IOException exception) {
            err.println("Storage error: " + exception.getMessage());
            return 3;
        }
    }

    private static Parsed parse(String[] args) {
        int index = 0;
        Path file = Path.of("data", "ledger.json");
        if (args.length > 0 && args[0].equals("--data")) {
            if (args.length < 2 || args[1].isBlank() || args[1].startsWith("--")) {
                throw new IllegalArgumentException("--data requires a file path before the command.");
            }
            file = Path.of(args[1]);
            index = 2;
        }
        String command = args.length > index ? args[index++] : "help";
        if (command.equals("--help") || command.equals("-h")) {
            command = "help";
        }
        if (!OPTIONS.containsKey(command)) {
            throw new IllegalArgumentException("Unknown command '" + command + "'. Run help.");
        }
        Map<String, String> values = new HashMap<>();
        while (index < args.length) {
            String name = args[index++];
            if (!name.startsWith("--") || !OPTIONS.get(command).contains(name.substring(2))) {
                throw new IllegalArgumentException("Unknown option '" + name + "' for " + command + ".");
            }
            if (index >= args.length || args[index].startsWith("--")) {
                throw new IllegalArgumentException(name + " requires a value.");
            }
            if (values.putIfAbsent(name.substring(2), args[index++]) != null) {
                throw new IllegalArgumentException("Duplicate option " + name + ".");
            }
        }
        return new Parsed(command, file, Map.copyOf(values));
    }

    private static void execute(Parsed parsed, Ledger ledger, PrintStream out) throws IOException {
        Map<String, String> options = parsed.options();
        switch (parsed.command()) {
            case "add" -> add(ledger, options, out);
            case "list" -> list(ledger, options, out);
            case "summary" -> printSummary(ledger, options, out);
            case "delete" -> delete(ledger, options, out);
            case "demo" -> {
                ledger.seedDemo(monthOrCurrent(options));
                out.println("Added 3 synthetic demo entries.");
            }
            default -> throw new IllegalArgumentException("Unsupported command.");
        }
    }

    private static void add(Ledger ledger, Map<String, String> options, PrintStream out) throws IOException {
        var entry = ledger.add(parseType(required(options, "type")), new BigDecimal(required(options, "amount")),
                required(options, "category"), LocalDate.parse(options.getOrDefault("date", LocalDate.now().toString())),
                options.getOrDefault("note", ""));
        out.println("Added " + entry.id());
    }

    private static void list(Ledger ledger, Map<String, String> options, PrintStream out) {
        YearMonth month = options.containsKey("month") ? YearMonth.parse(options.get("month")) : null;
        EntryType type = options.containsKey("type") ? parseType(options.get("type")) : null;
        var entries = ledger.list(month, type, options.get("category"));
        if (entries.isEmpty()) {
            out.println("No entries found.");
            return;
        }
        out.println("ID | Date | Type | Amount | Category | Note");
        for (Entry entry : entries) {
            out.printf("%s | %s | %s | USD %s | %s | %s%n", entry.id(), entry.date(), entry.type(),
                    entry.amount().toPlainString(), entry.category(), entry.note());
        }
    }

    private static void printSummary(Ledger ledger, Map<String, String> options, PrintStream out) {
        YearMonth month = monthOrCurrent(options);
        var summary = ledger.summary(month);
        out.println("Month: " + month);
        out.println("Income: USD " + summary.income().toPlainString());
        out.println("Expenses: USD " + summary.expenses().toPlainString());
        out.println("Balance: USD " + summary.balance().toPlainString());
        summary.expensesByCategory().forEach((category, amount) -> out.println("  " + category + ": USD " + amount.toPlainString()));
    }

    private static void delete(Ledger ledger, Map<String, String> options, PrintStream out) throws IOException {
        UUID id = UUID.fromString(required(options, "id"));
        if (!ledger.delete(id)) {
            throw new IllegalArgumentException("Entry not found: " + id);
        }
        out.println("Deleted " + id);
    }

    private static String required(Map<String, String> options, String name) {
        String value = options.get(name);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("--" + name + " is required.");
        }
        return value;
    }

    private static EntryType parseType(String value) {
        try {
            return EntryType.valueOf(value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Type must be income or expense.");
        }
    }

    private static YearMonth monthOrCurrent(Map<String, String> options) {
        return YearMonth.parse(options.getOrDefault("month", YearMonth.now().toString()));
    }

    private static void printHelp(PrintStream out) {
        out.println("Budget Tracker 1.0 - local USD ledger");
        out.println("Usage: java -jar target/budget-tracker.jar [--data FILE] COMMAND [OPTIONS]");
        out.println("Commands:");
        out.println("  add --type income|expense --amount 12.50 --category food [--date YYYY-MM-DD] [--note TEXT]");
        out.println("  list [--month YYYY-MM] [--type income|expense] [--category NAME]");
        out.println("  summary [--month YYYY-MM]   (defaults to the current local month)");
        out.println("  delete --id UUID");
        out.println("  demo [--month YYYY-MM]      (requires an empty ledger)");
        out.println("  help");
        out.println("Default data file: data/ledger.json. Global --data must precede the command.");
        out.println("Exit codes: 0 success, 2 invalid input/not found, 3 storage error.");
    }

    private record Parsed(String command, Path file, Map<String, String> options) {}
}
