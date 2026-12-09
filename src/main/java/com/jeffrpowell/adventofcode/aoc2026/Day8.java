package com.jeffrpowell.adventofcode.aoc2026;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import com.jeffrpowell.adventofcode.inputparser.InputParser;
import com.jeffrpowell.adventofcode.inputparser.InputParserFactory;
import com.jeffrpowell.adventofcode.inputparser.rule.Rule;

public class Day8 extends Solution2026<Rule> {
    @Override
    public int getDay() {
        return 8;
    }

    /**
     * Rule token indices (zero-based, corresponding to regex capture groups):
     * "seed": 0 = seed; "start": 0 = password start; "length": 0 = password length.
     */
    @Override
    public InputParser<Rule> getInputParser() {
        return InputParserFactory.getRuleParser("\\n", Map.of(
            "seed", Pattern.compile("Seed: ([a-z]+)"),
            "start", Pattern.compile("Password start: (\\d+)"),
            "length", Pattern.compile("Password length: (\\d+)")
        ));
    }

    @Override
    protected String part1(List<Rule> input) {
        String seed = input.get(0).getString(0);
        Integer passStart = input.get(1).getInt(0);
        Integer passLength = input.get(2).getInt(0);
        Integer minHashLength = passStart + passLength - 1;
        Character[] hash = new Character[minHashLength];
        for (int i = 0; i < seed.length(); i++) {
            hash[i] = seed.charAt(i);
        }
        int iterations = 0;
        int hashLength = seed.length();
        while (hashLength < minHashLength) {
            iterations++;
            hashLength += iterations;
        }
        int insertionPtr = seed.length();
        for (int iteration = 0; iteration < iterations; iteration++) {
            iterationloop:
            for (int i = iteration + iteration; i >= iteration; i--) {
                hash[insertionPtr++] = hash[i];
                if (insertionPtr == minHashLength) {
                    break iterationloop;
                }
            }
        }
        
        StringBuilder b = new StringBuilder();
        for (int i = passStart - 1; i < passStart - 1 + passLength; i++) {
            b.append(hash[i]);
        }
        return b.toString();
    }

    @Override
    protected String part2(List<Rule> input) {
        return null;
    }
}
