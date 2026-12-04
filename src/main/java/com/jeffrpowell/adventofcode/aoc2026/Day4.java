package com.jeffrpowell.adventofcode.aoc2026;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.jeffrpowell.adventofcode.inputparser.InputParser;
import com.jeffrpowell.adventofcode.inputparser.InputParserFactory;

public class Day4 extends Solution2026<List<String>>{
    @Override
    public int getDay() {
        return 4;
    }

    @Override
    public InputParser<List<String>> getInputParser() {
        return InputParserFactory.getTokenSVParser("");
    }

    @Override
    protected String part1(List<List<String>> input) {
        return input.stream()
            .map(this::minInstructions)
            .reduce(0L, Math::addExact).toString();
    }

    private long minInstructions(List<String> barcode) {
        int n = barcode.size();
        for (int period = 1; period < n; period++) {
            String[] required = new String[period];
            boolean consistent = true;
            for (int i = 0; i < n && consistent; i++) {
                String color = barcode.get(i);
                if (color.equals("?")) {
                    continue;
                }
                int slot = i % period;
                if (required[slot] == null) {
                    required[slot] = color;
                } else if (!required[slot].equals(color)) {
                    consistent = false;
                }
            }
            if (consistent) {
                return period;
            }
        }
        return n;
    }

    @Override
    protected String part2(List<List<String>> input) {
        List<String> giantBarcode = input.stream()
            .flatMap(List::stream)
            .collect(Collectors.toList());
        return Long.toString(minInstructions(giantBarcode));
    }

}
