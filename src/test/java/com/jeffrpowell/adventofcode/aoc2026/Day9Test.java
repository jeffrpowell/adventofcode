package com.jeffrpowell.adventofcode.aoc2026;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import com.jeffrpowell.adventofcode.Solution;
import com.jeffrpowell.adventofcode.TestDataLoader;

public class Day9Test {
    private Solution<?> day;

    @BeforeEach
    public void setUp() {
        day = new Day9();
    }

    @Test
    public void testPart1() {
        List<String> input = TestDataLoader.getTestData(day, 1);
        assertEquals("290521", day.parseAndRunPart1(input));
    }

    @Test
    public void testPart1_2() {
        List<String> input = TestDataLoader.getTestData(day, 2);
        assertEquals("1853455", day.parseAndRunPart1(input));
    }

    @Disabled
    @Test
    public void testPart2() {
        List<String> input = TestDataLoader.getTestData(day, 1);
        assertEquals("TODO", day.parseAndRunPart2(input)); // TODO: set once part 2 is unlocked
    }
}
