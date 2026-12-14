# Budget Tracker Java

A local command-line application for tracking income and expenses in USD. Built with Java 21, Maven, and precise `BigDecimal` amounts.

**Status:** functional portfolio MVP. This is a personal project, developed with AI assistance; no banking integrations or real financial records are included.

## Features

- Add income and expenses with category, date, and optional note.
- List entries, with optional month, type, and category filters.
- Show monthly income, expenses, balance, and spending by category.
- Delete an entry using its full identifier.
- Persist entries in a versioned JSON file, with one writer at a time and atomic file replacement.
- Generate a small synthetic dataset in an empty ledger.

## Requirements

- JDK 21 or newer; compiled for Java 21.
- Maven 3.9+.
- A local filesystem supporting file locks and atomic replacement.

Dependencies: Jackson Databind 2.23.1. Tests: JUnit Jupiter 5.14.5. Exact build-plugin versions are recorded in `pom.xml`.

## Build and test

```powershell
git clone https://github.com/crcardoza/budget-tracker-java.git
Set-Location budget-tracker-java
mvn clean verify
java -jar target/budget-tracker.jar help
```

The packaged JAR includes its runtime dependencies. The same Java commands work in PowerShell, bash, and other terminals.

## Try the demo

Use a separate data file for synthetic data:

```powershell
java -jar target/budget-tracker.jar --data data/demo.json demo --month 2026-12
java -jar target/budget-tracker.jar --data data/demo.json list
java -jar target/budget-tracker.jar --data data/demo.json summary --month 2026-12
```

Expected summary:

```text
Month: 2026-12
Income: USD 2500.00
Expenses: USD 925.50
Balance: USD 1574.50
  food: USD 125.50
  rent: USD 800.00
```

`demo` requires an empty ledger. Repeating it on the same file is rejected rather than mixing sample entries with existing records.

## Add and inspect entries

```powershell
java -jar target/budget-tracker.jar add --type income --amount 2500.00 --category salary --date 2026-12-01 --note "Synthetic monthly salary"
java -jar target/budget-tracker.jar add --type expense --amount 45.75 --category food --date 2026-12-02 --note "Demo groceries"
java -jar target/budget-tracker.jar list --month 2026-12 --type expense --category food
java -jar target/budget-tracker.jar summary --month 2026-12
```

The default file is `data/ledger.json`, relative to the terminal's current directory. An optional global `--data FILE` must appear before the command.

If omitted, entry dates and summary months use the computer's local date. Amounts must be positive, use a decimal point, and have at most two decimal places after removing trailing zeros; the maximum entry amount is USD 1,000,000,000,000.00. Categories are normalized to lowercase and accept 1-60 letters, numbers, spaces, underscores, or hyphens. Notes accept up to 500 characters without control characters.

## Delete an entry

Copy its full UUID from `add` or `list`, then replace the example identifier below:

```powershell
java -jar target/budget-tracker.jar delete --id 00000000-0000-0000-0000-000000000000
```

A missing identifier returns exit code 2. Deletion saves immediately; there is no undo feature. Keep private backups of data you want to retain.

## Exit codes and data handling

| Code | Meaning |
| --- | --- |
| 0 | Success |
| 2 | Invalid input, unknown command, or missing entry |
| 3 | Storage failure, invalid JSON, unsupported file format, or active writer |

A malformed ledger is reported and left unchanged. A `.lock` file coordinates local processes; its presence alone does not mean a process is running. Writes use a temporary file in the same directory and an atomic move. Limits are 100,000 entries and 20 MiB of stored JSON.

Data is plain local JSON. This single-user MVP has no authentication, encryption, synchronization, budget alerts, or multi-currency conversion. Keep data under `data/` so Git ignores it. This application makes no external network calls at runtime.

## Project layout

```text
src/main/java/dev/crcardoza/budget/
  Main.java                  command parsing, output, and exit codes
  Entry.java                 validated immutable financial entry
  EntryType.java             income / expense
  Ledger.java                use cases, filters, totals, and demo data
  JsonLedgerRepository.java  versioned JSON persistence and locking
src/test/java/               domain, persistence, and command-line tests
.github/workflows/ci.yml     Java 21 build and tests
```

Detailed personal learning manuals are kept outside this repository.
