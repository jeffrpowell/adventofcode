package com.jeffrpowell.adventofcode.aoc2026;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.jeffrpowell.adventofcode.algorithms.Grid;
import com.jeffrpowell.adventofcode.algorithms.Point2DUtils;
import com.jeffrpowell.adventofcode.inputparser.InputParser;
import com.jeffrpowell.adventofcode.inputparser.InputParserFactory;

public class Day3 extends Solution2026<List<String>>{
    @Override
    public int getDay() {
        return 3;
    }

    @Override
    public InputParser<List<String>> getInputParser() {
        return InputParserFactory.getTokenSVParser("");
    }

    @Override
    protected String part1(List<List<String>> input) {
        Grid<Boolean> g = new Grid<>(input, (gridChars, pt) -> 
            gridChars.get(Grid.d2i(pt.getY())).get(Grid.d2i(pt.getX())).equals("#"));
        Integer hits = 0;
        for (Point2D tree : g.entrySet().stream().filter(e -> Boolean.TRUE.equals(e.getValue())).map(Map.Entry::getKey).collect(Collectors.toSet())) {
            int size = 1;
            while (tree.getX() + size < g.getWidth() && tree.getY() + size < g.getHeight()) {
                hits += generateSquare(tree, size).stream().allMatch(test -> Boolean.TRUE.equals(g.getOrDefault(test, false))) ? 1 : 0;
                size++;
            }
        }
        return hits.toString();
    }

    private List<Point2D> generateSquare(Point2D start, int size) {
        return List.of(
            start,
            Point2DUtils.applyVectorToPt(new Point2D.Double(0, size), start),
            Point2DUtils.applyVectorToPt(new Point2D.Double(size, 0), start),
            Point2DUtils.applyVectorToPt(new Point2D.Double(size, size), start)
        );
    }

    @Override
    protected String part2(List<List<String>> input) {
        Grid<Boolean> g = new Grid<>(input, (gridChars, pt) -> 
            gridChars.get(Grid.d2i(pt.getY())).get(Grid.d2i(pt.getX())).equals("#"));
        Integer hits = 0;
        for (Point2D tree : g.entrySet().stream().filter(e -> Boolean.TRUE.equals(e.getValue())).map(Map.Entry::getKey).collect(Collectors.toSet())) {
            List<Point2D> startVectors = generateValidStartVectors(tree, g.getWidth(), g.getHeight());
            for (Point2D startVector : startVectors) {
                hits += generateSquarePt2(tree, startVector).stream().allMatch(test -> Boolean.TRUE.equals(g.getOrDefault(test, false))) ? 1 : 0;
            }
        }
        return hits.toString();
    }

    private List<Point2D> generateValidStartVectors(Point2D start, long width, long height) {
        List<Point2D> vectors = new ArrayList<>();
        long maxSquareWidth = width - Grid.d2i(start.getX()) - 1;
        long maxSquareHeight = height - Grid.d2i(start.getY()) - 1;
        long startX = Grid.d2i(start.getX());
        long startY = Grid.d2i(start.getY());
        for (int x = 1; x <= maxSquareWidth; x++) {
            for (int y = 0; y <= maxSquareHeight; y++) {
                if (
                    startX - y >= 0 &&
                    startY + x + y < height
                ) {
                    vectors.add(new Point2D.Double(x, y));
                }
            }
        }
        return vectors;
    }

    private List<Point2D> generateSquarePt2(Point2D start, Point2D startVector) {
        List<Point2D> pts = new ArrayList<>();
        Point2D lastPt = start;
        pts.add(start);
        lastPt = Point2DUtils.applyVectorToPt(startVector, lastPt);
        pts.add(lastPt);
        lastPt = Point2DUtils.applyVectorToPt(new Point2D.Double(-startVector.getY(), startVector.getX()), lastPt);
        pts.add(lastPt);
        lastPt = Point2DUtils.applyVectorToPt(new Point2D.Double(-startVector.getX(), -startVector.getY()), lastPt);
        pts.add(lastPt);
        return pts;
    }
}
