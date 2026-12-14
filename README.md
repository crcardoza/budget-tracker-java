# Budget Tracker Java

A guided learning project: build a console expense tracker from Java fundamentals, one small lesson at a time.

**Status: lesson 1 starter.** The current program prints a welcome message. Expense tracking, persistence, and a graphical interface are planned features; they are not implemented yet.

**Author:** [Carlos Raúl Cardoza Rodríguez](https://github.com/crcardoza)

## Start here

Lessons are written in Spanish. Read these in order:

1. [The learning path and how we will work](docs/ruta-de-aprendizaje.md).
2. [Lesson 0: language, tools, and versions](docs/00-entorno.md).
3. [Lesson 1: understand and run your first program](docs/01-primer-programa.md).
4. [Your practice log](docs/progreso.md).

## Current stack

| Component | Choice |
| --- | --- |
| Language | Java 21 |
| Tools | A JDK with `java` and `javac` |
| Framework | None in the fundamentals stage |
| Dependencies | Java standard library only |
| Version control | Git and GitHub |

Java 21 is the course baseline. A newer compatible JDK can also compile this example with `--release 21`. No preview features are used.

## Get the project

If you do not have a local copy yet, open a terminal in the folder where you keep your projects:

```powershell
git clone https://github.com/crcardoza/budget-tracker-java.git
Set-Location budget-tracker-java
```

If the project is already on your computer, open that existing folder instead. A [Spanish explanation of these commands](docs/00-entorno.md#cómo-obtener-el-proyecto) is included in lesson 0.

## Run the current lesson

Open a terminal in this repository's root folder. With JDK 21 or newer installed:

```powershell
javac --release 21 -encoding UTF-8 -d out src/Main.java
java -cp out Main
```

Expected output:

```text
Budget Tracker - Leccion 1
```

## Learning milestones

| Milestone | What we will build | Status |
| --- | --- | --- |
| 1 | A program that starts and prints a message | Starter available; learner practice pending |
| 2 | Variables and a balance using integer cents | Planned |
| 3 | User input, validation, conditions, and loops | Planned |
| 4 | Methods, classes, and an expense collection | Planned |
| 5 | Save and load demonstration data from a file | Planned |
| 6 | Automated tests and a documented console release | Planned |

When money is introduced, we will start with integer cents and later compare that approach with `BigDecimal` and decimal rounding rules.

## Learning method

Each lesson contains a short explanation, a small example, a prediction, an independent change, and a checkpoint. Progress is recorded after the learner demonstrates the change and explains the result.

This repository grows with the lessons. Starter code and coaching are AI-assisted; it is not presented as completed professional work.

## Official references

- [Learn Java](https://dev.java/learn/)
- [Getting started with Java](https://dev.java/learn/getting-started/)
- [Java language basics](https://dev.java/learn/language-basics/)
