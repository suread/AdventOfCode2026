package aoc;

import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static aoc.Day09.Direction.UP;
import static aoc.Day09.Direction.DOWN;
import static aoc.Day09.Direction.LEFT;
import static aoc.Day09.Direction.RIGHT;

public class Day09 implements Day {

    record Coords(int row, int column) {
        private Coords opposite() {
            return new Coords(-row, -column);
        }
    }

    enum Direction {
        UP(-1,0),
        DOWN(1,0),
        LEFT(0,-1),
        RIGHT(0,1);

        private final Coords offset;

        Direction(int r, int c) {
            offset = new Coords(r, c);
        }
        Coords offset() { return offset; }
    }

    enum Trace {
        VERTICAL('|', 2L,  UP, DOWN),
        HORIZONTAL  ('-', 3L,  LEFT, RIGHT),
        TOP_LEFT ('F', 5L,  DOWN, RIGHT),
        TOP_RIGHT ('7', 7L,  DOWN, LEFT),
        BOTTOM_LEFT ('L', 11L, UP, RIGHT),
        BOTTOM_RIGHT ('J', 13L, LEFT, UP),
        WALL       ('#', 0L),
        EMPTY      ('.', 0L);

        private final char symbol;
        private final long printCost;
        private final List<Coords> connections;

        Trace(char symbol, long printCost, Direction... dirs) {
            this.symbol = symbol;
            this.printCost = printCost;
            this.connections = Arrays.stream(dirs).map(Direction::offset).toList();
        }

        char symbol()              { return symbol; }
        long printCost()           { return printCost; }
        List<Coords> connections() { return connections; }

        private static Trace traceAt(int r, int c, List<String> board) {
            if (r < 0 || c < 0 || r >= board.size() || c >= board.getFirst().length()) return fromChar('#');
            return fromChar(board.get(r).charAt(c));
        }

        private static final Map<Character, Trace> BY_SYMBOL =
                Arrays.stream(values())
                        .collect(Collectors.toUnmodifiableMap(Trace::symbol, Function.identity()));

        static Trace fromChar(char c) {
            Trace t = BY_SYMBOL.get(c);
            if (t == null) throw new IllegalArgumentException("Unknown trace: " + c);
            return t;
        }

        private static final Direction[] DIRECTIONS = Direction.values();

        boolean validAt(int r, int c, List<String> pcb) {
            if (this == WALL || this == EMPTY) return false;
            for (Direction d : DIRECTIONS) {
                Coords offset = d.offset;
                Coords opposite = offset.opposite();
                Trace t = traceAt(r + offset.row, c + offset.column, pcb);
                if (t == EMPTY) continue;
                if (connections.contains(offset) != t.connections.contains(opposite)) return false;
            }
            return true;
        }

    }

    private long printCost(List<String> mainboard) {
        long total = 0;
        for (int r = 0; r < mainboard.size(); r++) {
            for (int c = 0; c < mainboard.get(r).length(); c++) {
                long positionFactor = 1L + r + 1000L * c;
                total += positionFactor * Trace.fromChar(mainboard.get(r).charAt(c)).printCost();
            }
        }
        return total;
    }

    private static final Trace[] TRACES = Trace.values();

    private String returnValid(int r, int c, List<String> mainboard) {
        String valid = "";
        for (Trace t : TRACES) {
            if (t.validAt(r, c, mainboard)) valid += t.symbol;
        }

        return valid;
    }

    @Override
    public String part1(List<String> lines) {
        List<String> pcb = lines;

        setConstrained(pcb);

        System.out.println(printCost(new ArrayList<>(Arrays.asList("F-7","|#|","L-J")))); // 50104
        System.out.println(printCost(new ArrayList<>(Arrays.asList(
                "F7F-.....7",
                "|||F..|L..",
                "..||FJL-..",
                "...LJF-..J",
                "L..7#L..-7",
                "F..JF-.F7|",
                "|F7#L..|||",
                "|||F...JLJ",
                "||||..---7",
                "LJLJL----J"
        )))); // 1853455

        int toFill = 0;
        for (String s : pcb) {
            System.out.println(s);
            toFill += StringUtils.countMatches(s, ".");
        }
        System.out.println(toFill);
        return String.valueOf(printCost(pcb));
    }

    private enum Outcome { CONTRADICTION, CHANGED, UNCHANGED }

    private boolean setConstrained(List<String> pcb) {
        Outcome result;
        do {
            result = sweep(pcb);
        } while (result == Outcome.CHANGED);
        return result != Outcome.CONTRADICTION;
    }
    private Outcome sweep(List<String> pcb) {
        boolean changed = false;
        int width = pcb.getFirst().length();   // computed once, not every iteration
        for (int r = 0; r < pcb.size(); r++) {
            for (int c = 0; c < width; c++) {
                Outcome result = trySetCell(pcb, r, c);
                if (result == Outcome.CONTRADICTION) return Outcome.CONTRADICTION;
                if (result == Outcome.CHANGED) changed = true;
            }
        }
        return changed ? Outcome.CHANGED : Outcome.UNCHANGED;
    }
    private Outcome trySetCell(List<String> pcb, int r, int c) {
        if (pcb.get(r).charAt(c) != '.') return Outcome.UNCHANGED;

        String valid = returnValid(r, c, pcb);
        if (valid.isEmpty()) return Outcome.CONTRADICTION;
        if (valid.length() > 1) return Outcome.UNCHANGED;

        String old = pcb.get(r);
        pcb.set(r, old.substring(0, c) + valid + old.substring(c+1));
        return Outcome.CHANGED;
    }
    // package private for testing
    boolean checkClosedLoop(List<String> pcb) {
        // a valid complete circuit won't drive us outside boundaries - any index out of bounds in here will be a
        // mistake somewhere - either in my circuit building or code here!

        boolean[][] checked = new boolean[pcb.size()][pcb.getFirst().length()];

        // I'm going to use the fact that both the example and my input have a trace in top left corner.
        // Input gets it by the end of part 1, so will have it after our initial call to setConstrained
        // Given there is a trace, the trace must be F, so we will set the direction of travel to be from
        // (0,0) to (1,0) - and once we have 2 points in order we always can trace where we go next
        int prevR = 0;
        int prevC = 0;

        int r = 1;
        int c = 0;
        checked[0][0] = true;
        checked[r][c] = true;

        while (!(r == 0 && c == 0)) {
            Trace trace  = Trace.fromChar(pcb.get(r).charAt(c));
            if (trace.symbol == '.') throw new IllegalArgumentException("Unexpected character '%c' at row %d, column %d".formatted(pcb.get(r).charAt(c), r, c));

            // walking the route - we have 2 possibilities, never reach . or # from a complete board.
            for (Coords o : trace.connections) {
                if (prevR == r+o.row && prevC == c+o.column) continue;
                checked[r+o.row][c+o.column] = true;
                prevR = r;
                prevC = c;
                r += o.row;
                c += o.column;
                break;
            }
        }

        return allCovered(pcb, checked);
    }

    private static boolean allCovered(List<String> pcb, boolean[][] checked) {
        int width = pcb.getFirst().length();
        for (int i = 0; i < pcb.size(); i++) {
            for (int j = 0; j < width; j++) {
                if (!checked[i][j] && pcb.get(i).charAt(j) != '#') return false;
            }
        }
        return true;
    }

    @Override
    public String part2(List<String> lines) {
        List<String> pcb = lines;

        setConstrained(pcb);
        // We have 1889 "." to replace after finding the damaged traces using method from part 1. That does not feel like a big number


        Optional<List<String>> finalPcb = buildPcb(new ArrayList<>(pcb));

        if (finalPcb.isEmpty())
            throw new IllegalArgumentException("No solution found");

        return String.valueOf(printCost(finalPcb.get()));
    }

    private Optional<List<String>> buildPcb(List<String> pcb) {
        Coords toChange = findFirstEmpty(pcb);
        if (toChange == null) {
            if (checkClosedLoop(pcb)) {
                return Optional.of(pcb);
            } else {
                return Optional.empty();
            }

        }
        for (Trace t : TRACES) {
            System.out.printf("%c check at coordinate %d, %d%n", t.symbol, toChange.row, toChange.column);
            if (!t.validAt(toChange.row, toChange.column, pcb)) continue;
            List<String> newPcb = new ArrayList<>(pcb);
            String old = newPcb.get(toChange.row);
            newPcb.set(toChange.row, old.substring(0, toChange.column) + t.symbol + old.substring(toChange.column+1));
            boolean valid = setConstrained(newPcb);
            if (!valid) return Optional.empty();
            Optional<List<String>> downStream = buildPcb2(new ArrayList<>(newPcb));
            if (downStream.isPresent()) return downStream;
        }

        return Optional.empty();
    }

    private Optional<List<String>> buildPcb2(List<String> pcb) {
        Coords toChange = findFirstEmpty(pcb);
        if (toChange == null) {
            if (checkClosedLoop(pcb)) {
                return Optional.of(pcb);
            } else {
                return Optional.empty();
            }

        }
        for (Trace t : TRACES) {
            if (!t.validAt(toChange.row, toChange.column, pcb)) continue;
            List<String> newPcb = new ArrayList<>(pcb);
            String old = newPcb.get(toChange.row);
            newPcb.set(toChange.row, old.substring(0, toChange.column) + t.symbol + old.substring(toChange.column+1));
            boolean valid = setConstrained(newPcb);
            if (!valid) return Optional.empty();
            Optional<List<String>> downStream = buildPcb2(new ArrayList<>(newPcb));
            if (downStream.isPresent()) return downStream;
        }

        return Optional.empty();
    }


    private Coords findFirstEmpty(List<String> pcb) {
        int width = pcb.getFirst().length();
        for (int r = 0; r < pcb.size(); r++) {
            for (int c = 0; c < width; c++) {
                if (pcb.get(r).charAt(c) == '.') return new Coords(r, c);
            }
        }
        return null;
    }
}

// finding a complete loop:
/*
find a "." - test fill it with any trace.
create a new ArrayList
do setConstrained
If we get an invalid grid - try same place, different trace. If all traces failed return null

find a "." - test fill it with any trace
etc...

if there is no "." - checkClosedLoop - fails -> return null, passes -> return ArrayList
 */
