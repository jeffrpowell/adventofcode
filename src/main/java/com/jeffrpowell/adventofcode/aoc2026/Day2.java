package com.jeffrpowell.adventofcode.aoc2026;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.jeffrpowell.adventofcode.inputparser.InputParser;
import com.jeffrpowell.adventofcode.inputparser.InputParserFactory;

public class Day2 extends Solution2026<List<String>>{
    @Override
    public int getDay() {
        return 2;
    }

    @Override
    public InputParser<List<String>> getInputParser() {
        return InputParserFactory.getTokenSVParser("");
    }

    private static final List<String> ORDER = List.of("r","o","y","g","b","v");
    private static final List<String> BACKWARDS_ORDER = List.of("r","v","b","g","y","o");
    record WaypointKey (String start, String end){}
    private static Map<WaypointKey, Integer> distances;

    static {
        distances = new HashMap<>();
        for (int start = 0; start < ORDER.size(); start++) {
            for (int end = 0; end < ORDER.size(); end++) {
                WaypointKey key = new WaypointKey(ORDER.get(start), ORDER.get(end));
                if (start == end) {
                    distances.put(key, ORDER.size());
                }
                else if (start < end) {
                    distances.put(key, end - start);
                }
                else {
                    distances.put(key, ORDER.size() - start + end);
                }
            }
        }
    }

    @Override
    protected String part1(List<List<String>> input) {
        List<String> program = Stream.concat(Stream.of("r"), input.get(0).stream()).collect(Collectors.toList());
        long steps = 0;
        for (int i = 0; i < program.size() - 1; i++) {
            WaypointKey key = new WaypointKey(program.get(i), program.get(i + 1));
            steps += distances.get(key);
        }
        return Long.toString(steps);
    }

    @Override
    protected String part2(List<List<String>> input) {
        List<String> program = Stream.concat(Stream.of("r"), input.get(0).stream()).collect(Collectors.toList());
        Map<String, Long> counts = program.stream().collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        String prior = BACKWARDS_ORDER.get(0);
        long steps = (counts.get(prior)-1) * 6;
        for (String current : BACKWARDS_ORDER) {
            if (current.equals(prior) || !counts.containsKey(current)){
                continue;
            }
            WaypointKey key = new WaypointKey(prior, current);
            steps += distances.get(key);
            steps += (counts.get(current)-1) * 6;
            prior = current;
        }
        return Long.toString(steps);
    }

}
