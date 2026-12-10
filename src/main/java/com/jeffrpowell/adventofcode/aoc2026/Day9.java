package com.jeffrpowell.adventofcode.aoc2026;

import java.awt.geom.Point2D;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.jeffrpowell.adventofcode.algorithms.Direction;
import com.jeffrpowell.adventofcode.algorithms.Grid;
import com.jeffrpowell.adventofcode.algorithms.Point2DUtils;
import com.jeffrpowell.adventofcode.inputparser.InputParser;
import com.jeffrpowell.adventofcode.inputparser.InputParserFactory;

public class Day9 extends Solution2026<List<String>> {
    @Override
    public int getDay() {
        return 9;
    }

    @Override
    public InputParser<List<String>> getInputParser() {
        return InputParserFactory.getTokenSVParser("");
    }

    enum Trace{
        DAMAGED("."),
        OBSTRUCTED("#"),
        VERTICAL("|", 2, Direction.DOWN, Direction.UP),
        HORIZONTAL("-", 3, Direction.RIGHT, Direction.LEFT),
        DOWNRIGHT("F", 5, Direction.DOWN, Direction.RIGHT),
        DOWNLEFT("7", 7, Direction.DOWN, Direction.LEFT),
        UPRIGHT("L", 11, Direction.UP, Direction.RIGHT),
        UPLEFT("J", 13, Direction.UP, Direction.LEFT);

        Set<Direction> connections;
        String s;
        int printCost;

        Trace(String s) {
            connections = Set.of();
            this.s = s;
            this.printCost = 0;
        }
        
        Trace(String s, int printCost, Direction d1, Direction d2) {
            connections = Set.of(d1, d2);
            this.s = s;
            this.printCost = printCost;
        }

        public static Trace fromString(String s) {
            return Arrays.stream(Trace.values())
                .filter(t -> t.s.equals(s))
                .findFirst().orElseThrow(IllegalArgumentException::new);
        }

        public static Trace fromConnectingDirections(Set<Direction> directions) {
            return Arrays.stream(Trace.values())
                .filter(t -> t.connections.equals(directions))
                .findFirst().orElseThrow(IllegalArgumentException::new);
        }

        public long cost(Point2D pt) {
            return printCost * (1 + Grid.d2i(pt.getY()) + 1000 * Grid.d2i(pt.getX()));
        }

        @Override
        public String toString() {
            return s;
        }
    }

    @Override
    protected String part1(List<List<String>> input) {
        Grid<Trace> grid = doPart1(input);
        return Long.toString(grid.entrySet().stream()
            .filter(e -> e.getValue() != Trace.DAMAGED && e.getValue() != Trace.OBSTRUCTED)
            .map(e -> e.getValue().cost(e.getKey()))
            .reduce(0L, Math::addExact)
        );
    }

    private Grid<Trace> doPart1(List<List<String>> input) {
        Grid<Trace> grid = new Grid<>(input, (gridChars, pt) -> 
            Trace.fromString(gridChars.get(Grid.d2i(pt.getY())).get(Grid.d2i(pt.getX()))));
        //Prefill the grid with corner traces (manually confirm your corners are DAMAGED and no other trace)
        grid.put(new Point2D.Double(0,0), Trace.DOWNRIGHT);
        grid.put(new Point2D.Double(0,grid.getHeight() - 1), Trace.UPRIGHT);
        grid.put(new Point2D.Double(grid.getWidth() - 1,0), Trace.DOWNLEFT);
        grid.put(new Point2D.Double(grid.getWidth() - 1,grid.getHeight() - 1), Trace.UPLEFT);
        
        boolean iterateAgain = true;
        while (iterateAgain) {
            iterateAgain = false;
            // printGrid(grid);
            Map<Point2D, Map<Direction, Trace>> pointsOfInterest = new HashMap<>();
            for (Map.Entry<Point2D, Trace> e : grid.entrySet()) {
                if (e.getValue() != Trace.DAMAGED) {
                    continue;
                }
                pointsOfInterest.put(
                    e.getKey(), 
                    Point2DUtils.getAdjacentPointsFromSource(e.getKey(), 0, grid.getWidth()-1, grid.getHeight()-1, 0, true, false)
                        .entrySet().stream()
                        .collect(Collectors.toMap(
                            Map.Entry::getKey,
                            e2 -> grid.get(e2.getValue())
                        ))
                );
            }
            for (Map.Entry<Point2D, Map<Direction, Trace>> e : pointsOfInterest.entrySet()) {
                Map<Direction, Trace> workableDirections = new HashMap<>();
                for (Map.Entry<Direction, Trace> e2 : e.getValue().entrySet()) {
                    if (
                        e2.getValue() != Trace.OBSTRUCTED
                        && 
                        e2.getValue() == Trace.DAMAGED
                        || e2.getValue().connections.contains(e2.getKey().opposite())) {
                        workableDirections.put(e2.getKey(), e2.getValue());
                    }
                }
                if (workableDirections.size() == 2) {
                    grid.put(e.getKey(), Trace.fromConnectingDirections(workableDirections.keySet()));
                    iterateAgain = true;
                }
                List<Trace> knownWorkingTraces = workableDirections.values().stream()
                .filter(t -> t != Trace.DAMAGED)
                .collect(Collectors.toList());
                if (knownWorkingTraces.size() == 2) {
                    grid.put(e.getKey(), Trace.fromConnectingDirections(
                        workableDirections.entrySet().stream()
                            .filter(e2 -> e2.getValue() != Trace.DAMAGED)
                            .map(Map.Entry::getKey)
                            .collect(Collectors.toSet())
                        ));
                    iterateAgain = true;
                }
            }
        }
        return grid;
    }

    @Override
    protected String part2(List<List<String>> input) {
        Grid<Trace> grid = doPart1(input);
        return null;
    }

    private void printGrid(Grid<Trace> grid) {
        grid.print(Trace::toString);
    }
}
