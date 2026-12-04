package com.jeffrpowell.adventofcode.aoc2026;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.jeffrpowell.adventofcode.Solution;
import com.jeffrpowell.adventofcode.TestDataLoader;

public class Day4Test
{
	private Solution<?> day;

	@BeforeEach
	public void setUp()
	{
		day = new Day4();
	}

	@Test
	public void testPart1()
	{
		List<String> input = TestDataLoader.getTestData(day, 1);
		assertEquals("4", day.parseAndRunPart1(input));
	}
}
