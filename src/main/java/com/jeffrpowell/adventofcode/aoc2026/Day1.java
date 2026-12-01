package com.jeffrpowell.adventofcode.aoc2026;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.jeffrpowell.adventofcode.inputparser.InputParser;
import com.jeffrpowell.adventofcode.inputparser.InputParserFactory;

public class Day1 extends Solution2026<Integer>{
    @Override
    public int getDay() {
        return 1;
    }

    @Override
    public InputParser<Integer> getInputParser() {
        return InputParserFactory.getIntegerParser();
    }

    @Override
    protected String part1(List<Integer> input) {
        Map<Integer, Long> counts = input.stream()
            .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        long product = counts.entrySet().stream()
            .sorted(Map.Entry.<Integer, Long>comparingByValue().reversed())
            .limit(3)
            .mapToLong(Map.Entry::getKey)
            .reduce(1L, (a, b) -> a * b);
        return Long.toString(product);
    }

    @Override
    protected String part2(List<Integer> input) {
        Map<Integer, Long> counts = input.stream()
            .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        long product = counts.entrySet().stream()
            .sorted(Map.Entry.comparingByValue())
            .limit(3)
            .mapToLong(Map.Entry::getKey)
            .reduce(1L, (a, b) -> a * b);
        return Long.toString(product);
    }

}
