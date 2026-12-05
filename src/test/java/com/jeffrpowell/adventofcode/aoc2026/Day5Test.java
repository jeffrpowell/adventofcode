package com.jeffrpowell.adventofcode.aoc2026;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.jeffrpowell.adventofcode.Solution;

public class Day5Test
{
	private Solution<?> day;

	@BeforeEach
	public void setUp()
	{
		day = new Day5();
	}

	@Test
	public void testPart1()
	{
		List<String> input = List.of("[9] [*9] [/2] [1->9] [oct] [bksp]");
		assertEquals("4268", day.parseAndRunPart1(input));
	}

	@Test
	public void testPart2()
	{
		List<String> input = List.of("[9] [*9] [/2] [1->9] [oct] [bksp]");
		assertEquals("35332647", day.parseAndRunPart2(input));
	}
}
