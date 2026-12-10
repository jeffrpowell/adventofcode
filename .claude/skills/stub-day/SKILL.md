---
name: stub-day
description: Scaffold an Advent of Code day — fetch the part 1 statement, create DayN.java with the best-fit InputParserFactory parser and stubbed part1/part2, and add a disabled DayNTest backed by sample input. Use when the user asks to set up, stub, or scaffold a day (e.g. "/stub-day 2026 8").
argument-hint: <year> <day>
---

# Stub an Advent of Code day

Arguments: `$ARGUMENTS` — a year (e.g. `2026`) and a day number (e.g. `8`). If either is missing or not a number, ask for it before doing anything. Below, `YYYY` is the year and `N` is the day (no zero padding).

Paths (relative to the repo root):

| What | Path |
|---|---|
| Solution | `src/main/java/com/jeffrpowell/adventofcode/aocYYYY/DayN.java` |
| Year base class | `src/main/java/com/jeffrpowell/adventofcode/aocYYYY/SolutionYYYY.java` |
| Test | `src/test/java/com/jeffrpowell/adventofcode/aocYYYY/DayNTest.java` |
| Sample input | `src/test/resources/YYYY/dayN.1` |

## 1. Pre-flight

- If `DayN.java`, `DayNTest.java`, or `dayN.1` already exists, stop and ask the user before overwriting. These may be work in progress.
- If `SolutionYYYY.java` does not exist, create it by copying an existing year's base class (e.g. `aoc2025/Solution2025.java`) and changing the package and the year.

## 2. Fetch the part 1 statement

Fetch `https://adventofcode.com/YYYY/day/N` the way AGENTS.md ("Fetching puzzle statements") describes:

1. `mcp__plugin_context-mode_context-mode__ctx_index` with `url` set to the puzzle URL.
2. `mcp__plugin_context-mode_context-mode__ctx_search` with `source` set to the URL returned by indexing, and `queries: [""]` to read the whole statement. Run targeted queries ("example input", "input format") if the statement comes back truncated.

If context-mode isn't available, fall back to `WebFetch`. If the page can't be fetched at all (puzzle not unlocked yet, network error), stop and tell the user. Don't make up a statement.

From the statement, note:
- the shape of one line of real input (and whether the input has blank-line-separated sections, a grid, headers, and so on)
- an example input that the statement gives an expected part 1 answer for, and that answer

## 3. Choose the parser

Scan the `inputparser` package so you see its current contents, not a remembered list. Read:
- `inputparser/InputParserFactory.java`: the static factory methods you'll call
- each parser class it builds (`StringParser`, `IntegerParser`, `LongParser`, `TokenSVParser`, `IntegerTokenSVParser`, `LongTokenSVParser`, `IntegerCSVParser`, `BigIntegerCSVParser`, `PreParser`, `SplitPartParser`, …), to confirm what each produces
- `inputparser/rule/` (`Rule`, `RuleParser`): regex-captured fields per line, with one or more named patterns
- `inputparser/section/` (`Section`, `SectionSplitStrategyFactory`): input split into blocks (blank lines, fixed line counts, tokens, regex headers)

Pick the parser that removes the most ad-hoc parsing from `part1`/`part2`. Rough guide:
- A grid of characters: `getTokenSVParser("")`, with `T` set to `List<String>`. This produces `List<List<String>>` input ready for `Grid`; see `aoc2026/Day3.java`.
- Free-form text: `getStringParser()`.
- One number per line: `getIntegerParser()` / `getLongParser()`.
- Delimited values per line: `getIntegerTokenSVParser(delim)`, `getLongTokenSVParser(delim)`, `getTokenSVParser(delim)`, or the CSV variants.
- Structured sentences, or several line shapes: `getRuleParser("\n", pattern)`, or the `Map<String, Pattern>` overload for multiple shapes.
- Distinct blocks (e.g. rules, a blank line, then updates): `getSectionParser(SectionSplitStrategyFactory.…)`.
- Two differently-shaped halves of each line: `getSplitPartParser(...)`.
- Input that needs a light cleanup before one of the above: wrap it in `getPreParser(fn, delegate)`.

Call the parser only through its `InputParserFactory` static method. Set the class's type parameter `T` to the parser's element type.

In roughly 98% of puzzles an existing parser fits. If a new parser would clearly serve this puzzle (and likely future ones) better, **don't build it**. Implement the next-best existing option, then describe the proposed parser to the user in your final message (what it would parse, its factory signature, and why it's better).

If part 2 is already known to need different parsing, still implement only `getInputParser()`. Mention the `getInputParserPart1()`/`getInputParserPart2()` overrides to the user instead.

## 4. Write `DayN.java`

Use the existing days in the same year package as the style reference (indentation, brace style, import order). Template:

```java
package com.jeffrpowell.adventofcode.aocYYYY;

import java.util.List;

import com.jeffrpowell.adventofcode.inputparser.InputParser;
import com.jeffrpowell.adventofcode.inputparser.InputParserFactory;

public class DayN extends SolutionYYYY<T> {
    @Override
    public int getDay() {
        return N;
    }

    @Override
    public InputParser<T> getInputParser() {
        return InputParserFactory.getXxxParser(...);
    }

    @Override
    protected String part1(List<T> input) {
        return null;
    }

    @Override
    protected String part2(List<T> input) {
        return null;
    }
}
```

- `part1` and `part2` stay stubs (`return null;`). Don't start solving the puzzle.
- For character-grid input parsed with `getTokenSVParser("")`, import `com.jeffrpowell.adventofcode.algorithms.Grid` and initialize `Grid<String> grid = new Grid<>(input);` in `part1` before `return null;`. Both parts take `List<List<String>> input`. If a tile conversion is already clear from the statement, the mapping constructor shown in `aoc2026/Day3.java` is available; otherwise preserve the string tiles.
- If the problem statement appears to involve two-dimensional grid coordinates (e.g. x/y positions, movement on a grid, or a map of cells), proactively add `import java.awt.geom.Point2D;` to `DayN.java`, even though the stubs don't use it yet.
- For a `Rule` parser with capture groups, add a short Javadoc on `getInputParser()` that lists what each group index holds (see `aoc2026/Day7.java`).

## 5. Write the sample input and test

Save the chosen example input to `src/test/resources/YYYY/dayN.1` exactly as the statement shows it. Keep blank lines and leading whitespace, and add no extra trailing blank line.

Write `DayNTest.java` in the style of the existing tests (e.g. `aoc2023/Day13Test.java`):

```java
package com.jeffrpowell.adventofcode.aocYYYY;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import com.jeffrpowell.adventofcode.Solution;
import com.jeffrpowell.adventofcode.TestDataLoader;

public class DayNTest {
    private Solution<?> day;

    @BeforeEach
    public void setUp() {
        day = new DayN();
    }

    @Disabled
    @Test
    public void testPart1() {
        List<String> input = TestDataLoader.getTestData(day, 1);
        assertEquals("<part 1 expected answer>", day.parseAndRunPart1(input));
    }

    @Disabled
    @Test
    public void testPart2() {
        List<String> input = TestDataLoader.getTestData(day, 1);
        assertEquals("TODO", day.parseAndRunPart2(input)); // TODO: set once part 2 is unlocked
    }
}
```

- Both tests carry `@Disabled` (JUnit Jupiter), because the stubs return `null`.
- The part 1 expected value is the answer the statement gives for that example. Part 2 usually isn't visible yet, so leave the `"TODO"` placeholder unless the fetched page shows a part 2 answer for the same example.

## 6. Verify

Run:

```bash
./mvnw -q test -Dtest=DayNTest
```

It must compile, and both tests should be reported as skipped. Fix any compile errors (usually a mismatched generic type or a missing import). Optionally, sanity-check the parser in a scratch run against the sample. Don't leave extra files behind.

## 7. Update Launcher

Automatically switch `src/main/java/com/jeffrpowell/adventofcode/Launcher.java` to the day just stubbed; don't ask for confirmation.

Read `Launcher.java`, update its year import to `com.jeffrpowell.adventofcode.aocYYYY.*` and set `Launcher.DAY` to `new DayN()`. Keep only one year's wildcard import to avoid ambiguous day class names (see AGENTS.md "Running a specific day"). Re-run the verification command after changing the launcher.

## 8. Report

Tell the user:
- the files you created
- which parser you chose and why, in one or two sentences
- the example and expected part 1 answer used in the test
- any suggestion for a new parser (from step 3)
- that `Launcher.DAY` and its year import now point to the newly stubbed day

Don't commit. The user commits each solution once it's done.
