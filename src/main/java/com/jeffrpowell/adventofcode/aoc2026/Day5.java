package com.jeffrpowell.adventofcode.aoc2026;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import com.jeffrpowell.adventofcode.inputparser.InputParser;
import com.jeffrpowell.adventofcode.inputparser.InputParserFactory;
import com.jeffrpowell.adventofcode.inputparser.rule.Rule;
import com.jeffrpowell.adventofcode.inputparser.rule.RuleListUtil;

public class Day5 extends Solution2026<Rule>{
    @Override
    public int getDay() {
        return 5;
    }

    enum OPS {APPEND, MULTIPLY, DIVIDE, REPLACE, OCT, BACKSPACE;
    
    }

    private static abstract class Button {
        public abstract int click(int display);
        public int verify(int oldDisplay, int newDisplay) {
            return newDisplay > 9999 ? oldDisplay : newDisplay;
        }
    }

    private static class Append extends Button {
        private String a;
        public Append(int a) {
            this.a = Integer.toString(a);
        }

        public int click(int display) {
            if (display == 0) return Integer.parseInt(a);
            return verify(display, Integer.parseInt(Integer.toString(display) + a));
        }
    }

    private static class Multiply extends Button {
        private int a;
        public Multiply(int a) {
            this.a = a;
        }

        public int click(int display) {
            return verify(display, display * a);
        }
    }

    private static class Divide extends Button {
        private int a;
        public Divide(int a) {
            this.a = a;
        }

        public int click(int display) {
            return verify(display, Math.floorDiv(display, a));
        }
    }

    private static class Replace extends Button {
        private String a;
        private String b;
        public Replace(int a, int b) {
            this.a = Integer.toString(a);
            this.b = Integer.toString(b);
        }

        public int click(int display) {
            return verify(display, Integer.parseInt(Integer.toString(display).replace(a, b)));
        }
    }

    private static class Oct extends Button {
        public int click(int display) {
            return verify(display, Integer.parseInt(Integer.toOctalString(display)));
        }
    }

    private static class Backspace extends Button {
        public int click(int display) {
            if (display < 10) return 0;
            String displayString = Integer.toString(display);
            return verify(display, Integer.parseInt(displayString.substring(0, displayString.length()-1)));
        }
    }

    @Override
    public InputParser<Rule> getInputParser() {
        return InputParserFactory.getRuleParser("\\s+", Map.of(
            "append", Pattern.compile("\\[(\\d+)\\]"),
            "multiply", Pattern.compile("\\[\\*(\\d+)\\]"),
            "divide", Pattern.compile("\\[/(\\d+)\\]"),
            "replace", Pattern.compile("\\[(\\d+)->(\\d+)\\]"),
            "oct", Pattern.compile("\\[oct\\]"),
            "bksp", Pattern.compile("\\[bksp\\]")
        ));
    }

    @Override
    protected String part1(List<Rule> input) {
        List<Button> buttons = new ArrayList<>();
        Map<String, List<Rule>> rules = RuleListUtil.groupByRulePatternKey(input);
        if (rules.containsKey("append")){
            buttons.addAll(rules.get("append").stream().map(r -> new Append(r.getInt(0))).collect(Collectors.toList()));
        }
        if (rules.containsKey("multiply")){
            buttons.addAll(rules.get("multiply").stream().map(r -> new Multiply(r.getInt(0))).collect(Collectors.toList()));
        }
        if (rules.containsKey("divide")){
            buttons.addAll(rules.get("divide").stream().map(r -> new Divide(r.getInt(0))).collect(Collectors.toList()));
        }
        if (rules.containsKey("replace")){
            buttons.addAll(rules.get("replace").stream().map(r -> new Replace(r.getInt(0), r.getInt(1))).collect(Collectors.toList()));
        }
        if (rules.containsKey("oct")){
            buttons.addAll(rules.get("oct").stream().map(r -> new Oct()).collect(Collectors.toList()));
        }
        if (rules.containsKey("bksp")){
            buttons.addAll(rules.get("bksp").stream().map(r -> new Backspace()).collect(Collectors.toList()));
        }
        Set<Integer> reachable = new HashSet<>();
        reachable.add(0);
        for (Button first : buttons) {
            reachable.add(first.click(0));
        for (Button second : buttons) {
            reachable.add(second.click(first.click(0)));
        for (Button third : buttons) {
            reachable.add(third.click(second.click(first.click(0))));
        }}}
        return Long.toString(reachable.stream().map(Long::valueOf).reduce(0L, Math::addExact));
    }

    @Override
    protected String part2(List<Rule> input) {
        List<Button> buttons = new ArrayList<>();
        Map<String, List<Rule>> rules = RuleListUtil.groupByRulePatternKey(input);
        if (rules.containsKey("append")){
            buttons.addAll(rules.get("append").stream().map(r -> new Append(r.getInt(0))).collect(Collectors.toList()));
        }
        if (rules.containsKey("multiply")){
            buttons.addAll(rules.get("multiply").stream().map(r -> new Multiply(r.getInt(0))).collect(Collectors.toList()));
        }
        if (rules.containsKey("divide")){
            buttons.addAll(rules.get("divide").stream().map(r -> new Divide(r.getInt(0))).collect(Collectors.toList()));
        }
        if (rules.containsKey("replace")){
            buttons.addAll(rules.get("replace").stream().map(r -> new Replace(r.getInt(0), r.getInt(1))).collect(Collectors.toList()));
        }
        if (rules.containsKey("oct")){
            buttons.addAll(rules.get("oct").stream().map(r -> new Oct()).collect(Collectors.toList()));
        }
        if (rules.containsKey("bksp")){
            buttons.addAll(rules.get("bksp").stream().map(r -> new Backspace()).collect(Collectors.toList()));
        }
        Set<Integer> reachable = new HashSet<>();
        reachable.add(0);
        int display = 0;
        clickTrail(display, reachable, buttons);
        return Long.toString(reachable.stream().map(Long::valueOf).reduce(0L, Math::addExact));
    }

    private void clickTrail(int display, Set<Integer> reached, List<Button> buttons) {
        for (Button button : buttons) {
            int newDisplay = button.click(display);
            boolean newNumberReached = reached.add(newDisplay);
            if (newNumberReached) {
                clickTrail(newDisplay, reached, buttons);
            }
        }
    }
}
