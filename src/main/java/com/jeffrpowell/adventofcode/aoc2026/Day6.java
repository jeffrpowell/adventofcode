package com.jeffrpowell.adventofcode.aoc2026;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import com.google.common.collect.Sets;
import com.jeffrpowell.adventofcode.algorithms.Point2DUtils;
import com.jeffrpowell.adventofcode.inputparser.InputParser;
import com.jeffrpowell.adventofcode.inputparser.InputParserFactory;
import com.jeffrpowell.adventofcode.inputparser.SplitPartParser.Part;

import java.awt.geom.Point2D;

public class Day6 extends Solution2026<Part<Integer, List<Integer>>> {
    @Override
    public int getDay() {
        return 6;
    }

    @Override
    public InputParser<Part<Integer, List<Integer>>> getInputParser() {
        return InputParserFactory.getSplitPartParser(
            Pattern.compile("\\s*-\\s*"),
            InputParserFactory.getIntegerParser(),
            InputParserFactory.getIntegerCSVParser());
    }

    @Override
    protected String part1(List<Part<Integer, List<Integer>>> input) {
        Map<Integer, List<Integer>> grid = new HashMap<>();
        for (Part<Integer, List<Integer>> part : input) {
            int value = part.firstPart();
            List<Integer> values = part.secondPart();
            grid.putIfAbsent(value, new ArrayList<>());
            grid.get(value).addAll(values);
            for (Integer recip : values) {
                grid.putIfAbsent(recip, new ArrayList<>());
                grid.get(recip).add(value);
            }
        }
        Set<Integer> corners = grid.entrySet().stream()
            .filter(e -> e.getValue().size() == 2)
            .map(Map.Entry::getKey)
            .collect(Collectors.toSet());
        Set<Integer> edges = grid.entrySet().stream()
            .filter(e -> e.getValue().size() == 3)
            .map(Map.Entry::getKey)
            .collect(Collectors.toSet());
        List<Set<Integer>> lightsAtHalfDistance = corners.stream()
            .map(corner -> findPointsAtDistance(corner, edges.size() / 4 + 2 - 1, grid))
            .collect(Collectors.toList());
        Set<Integer> intersection = Sets.intersection(
            Sets.intersection(lightsAtHalfDistance.get(0), lightsAtHalfDistance.get(1)),
            Sets.intersection(lightsAtHalfDistance.get(1), lightsAtHalfDistance.get(2))
        );
        return intersection.stream().findFirst().get().toString();
    }

    record BFSNode(Integer currentNode, Integer distance){}

    private Set<Integer> findPointsAtDistance(Integer corner, Integer maxDistance, Map<Integer, List<Integer>> grid) {
        Deque<BFSNode> q = new ArrayDeque<>();
        q.add(new BFSNode(corner, 0));
        Set<Integer> visited = new HashSet<>();
        Set<Integer> distanceLine = new HashSet<>();
        while(!q.isEmpty()) {
            BFSNode n = q.poll();
            boolean notSeenYet = visited.add(n.currentNode());
            if (notSeenYet && n.distance() < maxDistance) {
                grid.get(n.currentNode()).stream()
                    .filter(neighbor -> !visited.contains(neighbor))
                    .map(neighbor -> new BFSNode(neighbor, n.distance() + 1))
                    .forEach(q::add);
            }
            else if (n.distance() == maxDistance) {
                distanceLine.add(n.currentNode());
            }
        }
        return distanceLine;
    }

    private static Map<Integer, Point2D> anchorPoints = Map.of(
        1, new Point2D.Double(47,30),
        2, new Point2D.Double(29,59),
        3, new Point2D.Double(56,35)
    );

    @Override
    protected String part2(List<Part<Integer, List<Integer>>> input) {
        Map<Integer, List<Integer>> grid = new HashMap<>();
        for (Part<Integer, List<Integer>> part : input) {
            int value = part.firstPart();
            grid.putIfAbsent(value, new ArrayList<>());
            for (Integer neighbor : part.secondPart()) {
                grid.get(value).add(neighbor);
                grid.putIfAbsent(neighbor, new ArrayList<>());
                grid.get(neighbor).add(value);
            }
        }
        List<Integer> corners = grid.entrySet().stream()
            .filter(e -> e.getValue().size() == 2)
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());
        int cornerA = corners.get(0);
        Map<Integer, Integer> distancesA = findDistances(cornerA, grid);
        // The nearest other corner is adjacent, rather than diagonally opposite.
        int cornerB = corners.stream()
            .filter(corner -> corner != cornerA)
            .min(java.util.Comparator.comparingInt(distancesA::get))
            .orElseThrow();
        Map<Integer, Integer> distancesB = findDistances(cornerB, grid);
        int sideLength = distancesA.get(cornerB);
        Map<Integer, Point2D> coordinates = new HashMap<>();
        for (Integer light : grid.keySet()) {
            // With A=(0,0), B=(L,0): dA=u+v and dB=L-u+v.
            int u = (distancesA.get(light) - distancesB.get(light) + sideLength) / 2;
            int v = distancesA.get(light) - u;
            coordinates.put(light, new Point2D.Double(u, v));
        }

        // Swapping axes and choosing each axis's sign covers all eight symmetries.
        for (boolean swapAxes : new boolean[]{false, true}) {
            for (int xSign : new int[]{-1, 1}) {
                for (int ySign : new int[]{-1, 1}) {
                    Point2D first = orient(coordinates.get(1), swapAxes, xSign, ySign);
                    double offsetX = anchorPoints.get(1).getX() - first.getX();
                    double offsetY = anchorPoints.get(1).getY() - first.getY();
                    boolean matches = anchorPoints.entrySet().stream().allMatch(anchor -> {
                        Point2D point = orient(coordinates.get(anchor.getKey()), swapAxes, xSign, ySign);
                        return point.getX() + offsetX == anchor.getValue().getX()
                            && point.getY() + offsetY == anchor.getValue().getY();
                    });
                    if (matches) {
                        Point2D target = orient(coordinates.get(2026), swapAxes, xSign, ySign);
                        return (int)(target.getX() + offsetX) + "," + (int)(target.getY() + offsetY);
                    }
                }
            }
        }
        throw new IllegalStateException("No grid orientation matches all three anchors");
    }

    private Map<Integer, Integer> findDistances(int start, Map<Integer, List<Integer>> grid) {
        Map<Integer, Integer> distances = new HashMap<>();
        Deque<Integer> q = new ArrayDeque<>();
        distances.put(start, 0);
        q.add(start);
        while (!q.isEmpty()) {
            int current = q.poll();
            for (Integer neighbor : grid.get(current)) {
                if (!distances.containsKey(neighbor)) {
                    distances.put(neighbor, distances.get(current) + 1);
                    q.add(neighbor);
                }
            }
        }
        return distances;
    }

    private Point2D orient(Point2D point, boolean swapAxes, int xSign, int ySign) {
        return new Point2D.Double(
            xSign * (swapAxes ? point.getY() : point.getX()),
            ySign * (swapAxes ? point.getX() : point.getY()));
    }

    // Preserved attempt: Manhattan-distance contours can overlap along a segment.
    protected String part2Attempt1(List<Part<Integer, List<Integer>>> input) {
        Map<Integer, List<Integer>> grid = new HashMap<>();
        for (Part<Integer, List<Integer>> part : input) {
            int value = part.firstPart();
            List<Integer> values = part.secondPart();
            grid.putIfAbsent(value, new ArrayList<>());
            grid.get(value).addAll(values);
            for (Integer recip : values) {
                grid.putIfAbsent(recip, new ArrayList<>());
                grid.get(recip).add(value);
            }
        }
        Deque<BFSNode> q = new ArrayDeque<>();
        q.add(new BFSNode(2026, 0));
        Set<Integer> visited = new HashSet<>();
        Map<Integer, Integer> targetDistances = new HashMap<>();
        while(!q.isEmpty()) {
            BFSNode n = q.poll();
            boolean notSeenYet = visited.add(n.currentNode());
            if (n.currentNode() > 0 && n.currentNode() < 4) {
                // System.out.println("Found node " + n.currentNode() + "! Distance: " + n.distance());
                targetDistances.putIfAbsent(n.currentNode(), n.distance());
            }
            if (notSeenYet) {
                grid.get(n.currentNode()).stream()
                    .filter(neighbor -> !visited.contains(neighbor))
                    .map(neighbor -> new BFSNode(neighbor, n.distance() + 1))
                    .forEach(q::add);
            }
        }
        List<Set<Point2D>> pointsOfInterest = targetDistances.entrySet().stream()
            .map(e -> {
                Point2D anchorPt = anchorPoints.get(e.getKey());
                return Point2DUtils.ptsAtManhattenDistanceFromPt(anchorPt, e.getValue());
            })
            .collect(Collectors.toList());
        Set<Point2D> intersection = Sets.intersection(
            Sets.intersection(pointsOfInterest.get(0), pointsOfInterest.get(1)),
            pointsOfInterest.get(2)
        ); //Symptom of flawed logic: intersection has size 14--not 1
        System.out.println("Don't provide parentheses or decimals!");
        return intersection.stream().findFirst().get().toString();
    }
}
