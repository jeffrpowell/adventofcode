package com.jeffrpowell.adventofcode.aoc2026;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.jeffrpowell.adventofcode.Solution;
import com.jeffrpowell.adventofcode.TestDataLoader;

public class Day7Test
{
	private Solution<?> day;

	@BeforeEach
	public void setUp()
	{
		day = new Day7();
	}

	@Test
	public void testPart1()
	{
		List<String> input = TestDataLoader.getTestData(day, 1);
		assertEquals("10185,13797", day.parseAndRunPart1(input));
	}

	@Test
	public void testReverseDependency()
	{
		List<String> input = List.of(
			"A is at 10,20",
			"A is +3,-4 from SHOVEL");
		assertEquals("7,24", day.parseAndRunPart1(input));
	}

	@Test
	public void testPart2EliminatesUndeterminedLocations()
	{
		List<String> input = List.of(
			"X is between FS and CWMTWT",
			"FS is +153,-74 from VWGP",
			"QFFTF is -153,+74 from CWMTWT",
			"PVKRKB is between VWGP and QFFTF",
			"PVKRKB is at 100,200");
		assertEquals("253,126", day.parseAndRunPart2(input));
	}
}