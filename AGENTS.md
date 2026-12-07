# AGENTS.md

Advent of Code solutions in Java (JDK 25), built with Maven via the wrapper (`./mvnw`).

## Architecture

All code lives under `src/main/java/com/jeffrpowell/adventofcode/`:

- `Solution<T>` — abstract base for every puzzle. A solution supplies `getYear()`, `getDay()`, an `InputParser<T>` that turns raw input lines into a `List<T>`, and `part1`/`part2` methods that return the answer as a `String`. Override `getInputParserPart1()`/`getInputParserPart2()` when the parts need different parsing.
- `aocYYYY/` — one package per year. Each has a `SolutionYYYY<T>` base class that fixes `getYear()`, plus `Day1.java` … `Day25.java` (or `Day12.java` from 2025 on) extending it.
- `inputparser/` — reusable parsers, created through `InputParserFactory` (integers, CSV/token-separated lists, regex `Rule`s, blank-line `Section`s, pre-parsers, split-part parsers).
- `algorithms/` — shared helpers (grids, 2D/3D/N-D points, directions, permutations, power sets, sliding windows).
- `Launcher` — the entry point. It runs both parts of the one `Solution` in its static `DAY` field and prints each answer with its timing.

### Puzzle input

- Real inputs are stored at `src/main/resources/YYYY/dayN`. This directory is gitignored.
- If a day's input file is missing, `Launcher` downloads it from adventofcode.com using the session cookie in `src/main/resources/sessionToken` (also gitignored) and caches it at that path. An HTTP 400 response usually means the token has expired.
- Sample inputs for tests are stored at `src/test/resources/YYYY/dayN.K` and loaded with `TestDataLoader.getTestData(day, K)`.

### Fetching puzzle statements

For public puzzle pages (`https://adventofcode.com/YYYY/day/N`), use the context-mode tools when available:

1. Call `mcp__plugin_context-mode_context-mode__ctx_index` with `url` set to the puzzle URL.
2. Call `mcp__plugin_context-mode_context-mode__ctx_search` with `source` set to the URL returned by indexing and `queries: [""]` to read the indexed statement, or use targeted queries for the input format and sample.

This successfully retrieves the statement and sample input without authentication. In a context-mode-enabled session, a hook may block direct `WebFetch` calls; use the index/search flow instead. Personal puzzle inputs still require the session cookie described above, and part 2 may not appear on an unauthenticated page.

## Running a specific day

1. In `src/main/java/com/jeffrpowell/adventofcode/Launcher.java`, point the year import and the `DAY` field at the puzzle:
   ```java
   import com.jeffrpowell.adventofcode.aoc2025.*;
   // ...
   public static final Solution<?> DAY = new Day1();
   ```
   Import only one year's package with a wildcard, because every year defines classes named `Day1`, `Day2`, and so on.
2. Run:
   ```bash
   ./mvnw -q compile exec:java -Dexec.mainClass=com.jeffrpowell.adventofcode.Launcher
   ```

## Adding a new day

Create `aocYYYY/DayN.java` extending `SolutionYYYY<T>`. If it's a new year, first create the package and its `SolutionYYYY` base class (copy an existing one). Choose a parser from `InputParserFactory`. Optionally add `DayNTest` under `src/test/java/.../aocYYYY/` with sample input in `src/test/resources/YYYY/dayN.1`.

The `/stub-day <year> <day>` skill (`.claude/skills/stub-day/SKILL.md`) automates this. It fetches the statement, picks a parser, stubs `part1`/`part2`, and adds a `@Disabled` test with the sample input.

## Tests

```bash
./mvnw test                      # all tests
./mvnw test -Dtest=Day1Test      # one class (matches every year's Day1Test)
```
