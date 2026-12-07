package com.jeffrpowell.adventofcode.aoc2026;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Pattern;

import com.jeffrpowell.adventofcode.algorithms.Point2DUtils;
import com.jeffrpowell.adventofcode.inputparser.InputParser;
import com.jeffrpowell.adventofcode.inputparser.InputParserFactory;
import com.jeffrpowell.adventofcode.inputparser.rule.Rule;
import com.jeffrpowell.adventofcode.inputparser.rule.RuleListUtil;
import com.microsoft.z3.Context;
import com.microsoft.z3.Model;
import com.microsoft.z3.RatNum;
import com.microsoft.z3.RealExpr;
import com.microsoft.z3.Solver;
import com.microsoft.z3.Status;

public class Day7 extends Solution2026<Rule> {
    @Override
    public int getDay() {
        return 7;
    }

    /**
     * Rule token indices (zero-based, corresponding to regex capture groups):
     * "at": 0 = location name, 1 = x coordinate, 2 = y coordinate;
     * "from": 0 = location name, 1 = x offset, 2 = y offset, 3 = reference location;
     * "between": 0 = location name, 1 = first endpoint, 2 = second endpoint.
     */
    @Override
    public InputParser<Rule> getInputParser() {
        return InputParserFactory.getRuleParser("\n", Map.of(
            "at", Pattern.compile("([A-Z]+) is at ([+-]?\\d+,[+-]?\\d+)"),
            "from", Pattern.compile("([A-Z]+) is ([+-]?\\d+,[+-]?\\d+) from ([A-Z]+)"),
            "between", Pattern.compile("([A-Z]+) is between ([A-Z]+) and ([A-Z]+)")
        ));
    }

    @Override
    protected String part1(List<Rule> input) {
        return solve(input, "SHOVEL");
    }

    /*
        Weak, corner-cutting part 1 solution

    protected String part1(List<Rule> input) {
        Map<String, List<Rule>> groupedRules = RuleListUtil.groupByRulePatternKey(input);
        Map<String, Point2D> pts = new HashMap<>();
        groupedRules.get("at").stream().forEach(r -> pts.put(r.getString(0), r.getPoint2D(1)));
        Deque<Job> jobQueue = new ArrayDeque<>();
        Map<String, Job> jobMap = new HashMap<>();
        groupedRules.get("from").stream()
            .map(r -> new Job(r.getString(0), r.getPoint2D(1), r.getString(2)))
            .forEach(j -> {
                jobQueue.add(j);
                jobMap.put(j.ptName, j);
            });
        groupedRules.get("between").stream()
            .map(r -> new Job(r.getString(0), r.getString(1), r.getString(2)))
            .forEach(j -> {
                jobQueue.add(j);
                jobMap.put(j.ptName, j);
            });
        while (!jobQueue.isEmpty() && !pts.containsKey("SHOVEL")) {
            Job j = jobQueue.poll();
            if (
                !pts.containsKey(j.ref1) && !jobMap.containsKey(j.ref1) 
                || j.ref2 != null && !pts.containsKey(j.ref2) && !jobMap.containsKey(j.ref2)) {
                continue;
            }
            if (j.canRun(pts)) {
                pts.put(j.ptName, j.calculate(pts));
            }
            else {
                jobQueue.add(j);
            }
        }
        Point2D shovel = pts.get("SHOVEL");
        return shovel.getX()+","+shovel.getY();
    }
    */
    private static class Job {

        String ptName;
        Point2D vector;
        String ref1;
        Optional<String> ref2;
        Function<Map<String, Point2D>, Point2D> calculate;
        
        /**
         * FromJob constructor
         * @param ptName
         * @param vector
         * @param ref1
         */
        public Job(String ptName, Point2D vector, String ref1) {
            this.ptName = ptName;
            this.vector = vector;
            this.ref1 = ref1;
            this.ref2 = Optional.empty();
            this.calculate = knownPoints -> Point2DUtils.applyVectorToPt(this.vector, knownPoints.get(this.ref1));
        }

        /**
         * BetweenJob constructor
         * @param ptName
         * @param ref1
         * @param ref2
         */
        public Job(String ptName, String ref1, String ref2) {
            this.ptName = ptName;
            this.ref1 = ref1;
            this.ref2 = Optional.of(ref2);
            this.calculate = knownPoints -> Point2DUtils.midpoint(knownPoints.get(this.ref1), knownPoints.get(this.ref2.get()));
        }

        public boolean canRun(Map<String, Point2D> knownPoints) {
            if (!knownPoints.containsKey(ref1)) {
                return false;
            }
            return ref2.map(knownPoints::containsKey).orElse(true);
        }

        public Point2D calculate(Map<String, Point2D> knownPoints) {
            return calculate.apply(knownPoints);
        }

        public List<String> dependencies() {
            if (ref2.isPresent()) {
                return List.of(ref1, ref2.get());
            }
            else {
                return List.of(ref1);
            }
        }
    }
    
    @Override
    protected String part2(List<Rule> input) {
        return solve(input, "X");
    }

    @SuppressWarnings("unchecked")
    private String solve(List<Rule> input, String target) {
        // Rules are simultaneous equations, including references without their own rule.
        // Solve each axis independently with exact real arithmetic; only the target
        // must be unique, not every intermediate location.
        try (Context ctx = new Context()) {
            String[] coordinates = new String[2];
            for (int axis = 0; axis < coordinates.length; axis++) {
                Solver solver = ctx.mkSolver();
                Map<String, RealExpr> variables = new HashMap<>();
                Function<String, RealExpr> variable = name -> variables.computeIfAbsent(name, ctx::mkRealConst);
                for (Rule rule : input) {
                    RealExpr location = variable.apply(rule.getString(0));
                    switch (rule.getRulePatternKey()) {
                        case "at" -> solver.add(ctx.mkEq(location,
                            ctx.mkReal(rule.getString(1).split(",")[axis].replace("+", ""))));
                        case "from" -> solver.add(ctx.mkEq(location, ctx.mkAdd(
                            variable.apply(rule.getString(2)),
                            ctx.mkReal(rule.getString(1).split(",")[axis].replace("+", "")))));
                        case "between" -> solver.add(ctx.mkEq(ctx.mkMul(ctx.mkReal(2), location),
                            ctx.mkAdd(variable.apply(rule.getString(1)), variable.apply(rule.getString(2)))));
                        default -> throw new IllegalArgumentException("Unknown location rule: " + rule.getRulePatternKey());
                    }
                }
                RealExpr targetVariable = variable.apply(target);
                Status status = solver.check();
                if (status != Status.SATISFIABLE) {
                    throw new IllegalArgumentException("Location constraints are not satisfiable: " + status);
                }
                Model model = solver.getModel();
                RatNum value = (RatNum) model.evaluate(targetVariable, true);
                solver.add(ctx.mkNot(ctx.mkEq(targetVariable, value)));
                Status uniqueness = solver.check();
                if (uniqueness != Status.UNSATISFIABLE) {
                    throw new IllegalArgumentException("Coordinates for " + target + " are not uniquely determined: " + uniqueness);
                }
                coordinates[axis] = value.getBigIntDenominator().equals(java.math.BigInteger.ONE)
                    ? value.getBigIntNumerator().toString()
                    : Double.toString(value.getBigIntNumerator().doubleValue()
                        / value.getBigIntDenominator().doubleValue());
            }
            return String.join(",", coordinates);
        }
    }

    private String solve_nearlyThere(List<Rule> input, String target) {
        Map<String, List<Rule>> groupedRules = RuleListUtil.groupByRulePatternKey(input);
        Map<String, Point2D> pts = new HashMap<>();
        groupedRules.get("at").stream().forEach(r -> pts.put(r.getString(0), r.getPoint2D(1)));
        Map<String, List<Job>> jobs = new HashMap<>();
        groupedRules.get("from").stream()
            .map(r -> new Job(r.getString(0), r.getPoint2D(1), r.getString(2)))
            .filter(j -> !pts.containsKey(j.ptName))
            .forEach(j -> {
                jobs.computeIfAbsent(j.ptName, ignore -> new ArrayList<>());
                jobs.get(j.ptName).add(j);
            });
        groupedRules.get("between").stream()
            .map(r -> new Job(r.getString(0), r.getString(1), r.getString(2)))
            .filter(j -> !pts.containsKey(j.ptName))
            .forEach(j -> {
                jobs.computeIfAbsent(j.ptName, ignore -> new ArrayList<>());
                jobs.get(j.ptName).add(j);
            });
        Point2D targetPt = getPointRecursive(jobs.get(target), pts, jobs);
        System.out.println("Don't include the decimal values!");
        return targetPt.getX()+","+targetPt.getY();
    }

    private Point2D getPointRecursive(List<Job> jobs, Map<String, Point2D> pts, Map<String, List<Job>> jobMap) {
        for (Job job : jobs) {
            if (pts.containsKey(job.ptName)) {
                return pts.get(job.ptName);
            }
            if (job.canRun(pts)) {
                Point2D pt = job.calculate(pts);
                pts.put(job.ptName, pt);
                return pt;
            }
            List<String> dependencies = job.dependencies();
            boolean skipJob = false;
            for (String name : dependencies) {
                if (!skipJob && !pts.containsKey(name)) {
                    if (jobMap.containsKey(name)) {
                        try {
                            pts.put(name, getPointRecursive(jobMap.get(name), pts, jobMap));
                        }
                        catch (IllegalArgumentException e) {
                            skipJob = true;
                        }
                    }
                    else {
                        // dead-end, we'll never discover where this point is at
                        skipJob = true;
                    } 
                }
            }
            if (skipJob) {
                continue;
            }
            else {
                Point2D pt = job.calculate(pts);
                pts.put(job.ptName, pt);
                return pt;
            }
        }
        throw new IllegalArgumentException("You gave me jobs that don't have any fully resolvable dependencies for " + jobs.get(0).ptName);
    }
}
