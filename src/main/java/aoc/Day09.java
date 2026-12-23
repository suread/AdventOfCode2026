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
            return fromChar(getPcbCharAt(board, r, c));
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

    static class Island {
        Island (List<String> pcb, Set<Coords> shape, int minR, int maxR, int minC, int maxC) {
            top = minR;
            left = minC;
            width = maxC - minC + 1;
            height = maxR - minR + 1;
            bottom = maxR;
            right = maxC;
            this.shape = shape;
            possibleCombinations = new ArrayList<>();
            board = makeNewBoard(pcb);
        }
        int top;
        int left;
        int width;
        int height;
        int bottom;
        int right;
        Set<Coords> shape;
        List<String> board;
        List<List<String>> possibleCombinations;

        // don't make a board - make the functions that process it accept a restricted area.
        // use setConstrained(pcb, top, bottom, left, right)
        private List<String> makeNewBoard(List<String> pcb) {
            // board needs to have boundary of at least 1 known node around it.
            List<String> newBoard = new ArrayList<>();
//            for (int r = top - 1; r <= bottom + 1; r++) {
//                newBoard.add(pcb.get(r).substring(left -1, right + 2));
//            }
            newBoard.add("#".repeat(width + 4));
            return newBoard;
        }
    }

    private long printCost(List<String> mainboard) {
        long total = 0;
        for (int r = 0; r < mainboard.size(); r++) {
            for (int c = 0; c < mainboard.get(r).length(); c++) {
                long positionFactor = 1L + r + 1000L * c;
                total += positionFactor * Trace.fromChar(getPcbCharAt(mainboard, r, c)).printCost();
            }
        }
        return total;
    }

    private static final Trace[] TRACES = Trace.values();

    private static List<Trace> returnValid(int r, int c, List<String> mainboard) {
    List<Trace> valid = new ArrayList<>();
        for (Trace t : TRACES) {
            if (t.validAt(r, c, mainboard)) valid.add(t);
        }

        return valid;
    }

    @Override
    public String part1(List<String> lines) {
        List<String> pcb = lines;

        setConstrained(pcb);

        int toFill = 0;
        for (String s : pcb) {
            toFill += StringUtils.countMatches(s, ".");
        }
        System.out.println(toFill);
        return String.valueOf(printCost(pcb));
    }

    private enum Outcome { CONTRADICTION, CHANGED, UNCHANGED }

    static boolean setConstrained(List<String> pcb) {
        return setConstrained(pcb, 0, pcb.size()-1, 0, pcb.getFirst().length()-1);
    }
    static boolean setConstrained(List<String> pcb, int minR, int maxR, int minC, int maxC) {
        Outcome result;
        do {
            result = sweep(pcb, minR, maxR, minC, maxC);
        } while (result == Outcome.CHANGED);
        return result != Outcome.CONTRADICTION;
    }

    private static Outcome sweep(List<String> pcb, int minR, int maxR, int minC, int maxC) {
        boolean changed = false;
        for (int r = minR; r < maxR + 1; r++) {
            for (int c = minC; c < maxC + 1; c++) {
                Outcome result = trySetCell(pcb, r, c);
                if (result == Outcome.CONTRADICTION) return Outcome.CONTRADICTION;
                if (result == Outcome.CHANGED) changed = true;
            }
        }
        return changed ? Outcome.CHANGED : Outcome.UNCHANGED;
    }
    private static Outcome trySetCell(List<String> pcb, int r, int c) {
        if (getPcbCharAt(pcb, r, c) != '.') return Outcome.UNCHANGED;

        List<Trace> valid = returnValid(r, c, pcb);
        if (valid.isEmpty()) return Outcome.CONTRADICTION;
        if (valid.size() > 1) return Outcome.UNCHANGED;

        String old = pcb.get(r);
        pcb.set(r, old.substring(0, c) + valid.getFirst().symbol + old.substring(c+1));
        return Outcome.CHANGED;
    }

    LoopOutcome checkClosedLoop(List<String> pcb) {
        return checkClosedLoop(pcb, 0, 0);
    }

    private enum LoopOutcome { UNDETERMINED, COMPLETE, SMALL_LOOP }

    // package private for testing
    LoopOutcome checkClosedLoop(List<String> pcb, int startR, int startC) {
        // a valid complete circuit won't drive us outside boundaries - any index out of bounds in here will be a
        // mistake somewhere - either in my circuit building or code here!

        boolean[][] checked = new boolean[pcb.size()][pcb.getFirst().length()];

        int prevR = startR;
        int prevC = startC;

        if (getPcbCharAt(pcb, startR, startC) == '.' || getPcbCharAt(pcb, startR, startC) == '#') {
            return LoopOutcome.UNDETERMINED;
        }
        int r = 1;
        int c = 0;
        checked[0][0] = true;
        checked[r][c] = true;

        while (!(r == 0 && c == 0)) {
            Trace trace  = Trace.fromChar(getPcbCharAt(pcb, r, c));
            if (trace.symbol == '.') throw new IllegalArgumentException("Unexpected character '%c' at row %d, column %d".formatted(getPcbCharAt(pcb, r, c), r, c));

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

        return allCovered(pcb, checked) ? LoopOutcome.COMPLETE : LoopOutcome.SMALL_LOOP;
    }

    private static boolean allCovered(List<String> pcb, boolean[][] checked) {
        int width = pcb.getFirst().length();
        for (int i = 0; i < pcb.size(); i++) {
            for (int j = 0; j < width; j++) {
                if (!checked[i][j] && getPcbCharAt(pcb, i, j) != '#') return false;
            }
        }
        return true;
    }

    private static char getPcbCharAt(List<String> pcb, int r, int c) {
        return pcb.get(r).charAt(c);
    }


    @Override
    public String part2(List<String> lines) {
        List<String> pcb = lines;

        setConstrained(pcb);
        // We have 1889 "." to replace after finding the damaged traces using method from part 1. That does not feel like a big number - but it is!

        Map<Coords, List<Trace>> undetermined = classifyUndetermined(pcb);

        LoopOutcome finished = LoopOutcome.UNDETERMINED;
        do {
            System.out.printf("Coords to fill currently at %d", undetermined.size());

            Iterator<Map.Entry<Coords, List<Trace>>> it = undetermined.entrySet().iterator();
            while (it.hasNext()) {
                var entry = it.next();
                var key = entry.getKey();
                var traceList = entry.getValue();
                if (getPcbCharAt(pcb, key.row(), key.column()) != '.' ) {
                    it.remove();
                    continue;
                }
                removeUnconnectable(pcb, key.row(), key.column(), traceList);

                Map<Trace, List<String>> boards = new EnumMap<>(Trace.class);

                Iterator<Trace> traceIterator = traceList.iterator();
                while (traceIterator.hasNext()) {
                    Trace t = traceIterator.next();
                    List<String> testBoard = new ArrayList<>(pcb);
                    Optional<LoopOutcome> outcome = testTrace(testBoard, key.row(), key.column(), t);
                    if (outcome.isEmpty()) {
                        traceIterator.remove();
                    } else {
                        switch (outcome.get()) {
                            case LoopOutcome.COMPLETE -> {
                                return String.valueOf(printCost(testBoard));
                            }
                            case LoopOutcome.SMALL_LOOP -> traceIterator.remove();
                            case LoopOutcome.UNDETERMINED -> boards.put(t, testBoard);
                        }
                    }
                }
                if (traceList.isEmpty()) {
                    throw new IllegalArgumentException(String.format("We have nothing left for %d, %d", key.row(), key.column()));
                }
                if (traceList.size() == 1) {
                    pcb = boards.get(traceList.getFirst());
                    it.remove();
                }
            }

        } while (finished != LoopOutcome.COMPLETE);

        Optional<List<String>> finalPcb = buildPcb(new ArrayList<>(pcb));

        if (finalPcb.isEmpty())
            throw new IllegalArgumentException("No solution found");

        return String.valueOf(printCost(finalPcb.get()));
    }

    private Optional<LoopOutcome> testTrace(List<String> testBoard, int row, int column, Trace t) {
        String oldRow = testBoard.get(row);
        testBoard.set(row, oldRow.substring(0, column) + t.symbol + oldRow.substring(column+1));

        Optional<List<Coords>> changed = setConstrained2(testBoard);

        if (changed.isEmpty()) return Optional.empty();


        boolean[][] checked = new boolean[testBoard.size()][testBoard.getFirst().length()];

        for (Coords c : changed.get()) {
            LoopOutcome loop = checkClosedLoop2(testBoard, checked, c.row(), c.column());
            if (loop == LoopOutcome.SMALL_LOOP || loop == LoopOutcome.COMPLETE) return Optional.of(loop);
        }

        return Optional.of(LoopOutcome.UNDETERMINED);
    }

    LoopOutcome checkClosedLoop2(List<String> pcb, boolean[][] checked, int startR, int startC) {
        // a valid complete circuit won't drive us outside boundaries - any index out of bounds in here will be a
        // mistake somewhere - either in my circuit building or code here!

        // this should never happen - because any coords passed in should be a changed trace
        if (getPcbCharAt(pcb, startR, startC) == '.' || getPcbCharAt(pcb, startR, startC) == '#') {
            throw new IllegalArgumentException("Unexpected character '%c' at row %d, column %d".formatted(getPcbCharAt(pcb, startR, startC), startR, startC));
        }

        int prevR = startR;
        int prevC = startC;

        int r = startR;
        int c = startC;
        checked[prevR][prevC] = true;
        checked[r][c] = true;

        do {
            Trace trace = Trace.fromChar(getPcbCharAt(pcb, r, c));

            for (Coords o : trace.connections) {
                if (getPcbCharAt(pcb, r+o.row, c+o.column) == '.') return LoopOutcome.UNDETERMINED;
                if (!(prevR == r+o.row && prevC == c+o.column)) {
                    checked[r + o.row][c + o.column] = true;
                    prevR = r;
                    prevC = c;
                    r += o.row;
                    c += o.column;
                    break;
                }
            }
        } while (!(r == startR && c == startC));

        return allCovered(pcb, checked) ? LoopOutcome.COMPLETE : LoopOutcome.SMALL_LOOP;
    }

    private Optional<List<Coords>> setConstrained2(List<String> pcb) {
        List<Coords> changed = new ArrayList<>();
        Optional<List<Coords>> next;
        do {
            next = sweep2(pcb);
            if (next.isEmpty()) return next;
            changed.addAll(next.get());
        } while (!next.get().isEmpty());
        return Optional.of(changed);

    }

    private static Optional<List<Coords>> sweep2(List<String> pcb) {
        List<Coords> changed2 = new ArrayList<>();
        for (int r = 0; r < pcb.size(); r++) {
            for (int c = 0; c < pcb.getFirst().length(); c++) {
                Outcome result = trySetCell(pcb, r, c);
                if (result == Outcome.CONTRADICTION) return Optional.empty();
                if (result == Outcome.CHANGED) changed2.add(new Coords(r,c));
            }
        }
        return Optional.of(changed2);
    }

    Map<Coords, List<Trace>> classifyUndetermined(List<String> pcb) {
        Map<Coords, List<Trace>>undetermined = new HashMap<>();
        for (int r = 0; r < pcb.size(); r++) {
            for (int c = 0; c < pcb.getFirst().length(); c++) {
                if (getPcbCharAt(pcb, r, c) != '.') continue;
                undetermined.put(new Coords(r,c), returnValid(r,c,pcb));
            }
        }
        return undetermined;
    }

    private void removeUnconnectable(List<String> pcb, int r, int c, List<Trace> traces) {
        traces.removeIf(t -> !t.validAt(r, c, pcb));
    }

    private long nodeCount = 0;
    private int batchMinDepth = Integer.MAX_VALUE;
    private int batchMaxDepth = 0;
    private long batchStart;

    private Optional<List<String>> buildPcb(List<String> pcb) {
        batchStart = System.nanoTime();
        return buildPcb(pcb, 0);
    }


    private Optional<List<String>> buildPcb(List<String> pcb, int depth) {
        depth++;
        batchMaxDepth = Math.max(batchMaxDepth, depth);
        batchMinDepth = Math.min(batchMinDepth, depth);

        Coords toChange = findFirstEmpty(pcb);
        if (toChange == null) {
            if (checkClosedLoop(pcb) == LoopOutcome.COMPLETE) {
                return Optional.of(pcb);
            } else {
                return Optional.empty();
            }

        }
        for (Trace t : TRACES) {
//            System.out.printf("%c check at coordinate %d, %d%n", t.symbol, toChange.row, toChange.column);
            if (!t.validAt(toChange.row, toChange.column, pcb)) continue;
            if (nodeCount < 5) {
                System.out.printf("nodeCount %d: %c at row %d col %d%n",nodeCount, t.symbol(), toChange.row, toChange.column);
            }
            List<String> newPcb = new ArrayList<>(pcb);
            String old = newPcb.get(toChange.row);
            newPcb.set(toChange.row, old.substring(0, toChange.column) + t.symbol + old.substring(toChange.column+1));
            boolean valid = setConstrained(newPcb);
            if (!valid) return Optional.empty();
            nodeCount++;
            if (nodeCount % 10000 == 0) {
                long elapsedNanos = System.nanoTime() - batchStart;
                System.out.printf("Node count: %d, current depth: %d, deepest: %d unfilled (deepest): %d%n", nodeCount, depth, 0, 0);
                System.out.printf("Batch time: %.2f s Batch min depth: %d Batch max depth: %d%n", elapsedNanos/1_000_000_000.0, batchMinDepth, batchMaxDepth);
                batchStart = System.nanoTime();
                batchMinDepth = Integer.MAX_VALUE;
                batchMaxDepth = 0;

            }
            Optional<List<String>> downStream = buildPcb(new ArrayList<>(newPcb), depth);
            if (downStream.isPresent()) return downStream;
        }

        return Optional.empty();
    }



    private Coords findFirstEmpty(List<String> pcb) {
        int width = pcb.getFirst().length();
        for (int r = 0; r < pcb.size(); r++) {
            for (int c = 0; c < width; c++) {
                if (getPcbCharAt(pcb, r, c) == '.') return new Coords(r, c);
            }
        }
        return null;
    }

    private static final List<Island> islands = new ArrayList<>();

    static void buildIslands(List<String> pcb) {
        int width = pcb.getFirst().length();
        boolean[][] checked = new boolean[pcb.size()][width];

        for (int r = 0; r < pcb.size(); r ++) {
            for (int c = 0; c < width; c++) {
                if (getPcbCharAt(pcb, r, c) != '.') {
                    checked[r][c] = true;
                } else {
                    islands.add(makeIsland(pcb, checked, r, c));
                    Island i = islands.getFirst();
                    pcb.set(0, pcb.getFirst().substring(0,9) + "7" + pcb.getFirst().substring(10));
                    setConstrained(pcb, i.top, i.bottom, i.left, i.right);
                    for (String s : pcb) {
                        System.out.println(s);
                    }
                    int z = 0;


                }

            }
        }

    }

    private static Island makeIsland(List<String> pcb, boolean[][] checked, int r, int c) {
        int minR = r;
        int maxR = r;
        int minC = c;
        int maxC = c;
        Set<Coords> shape = new HashSet<>();

        List<Coords> queue = new ArrayList<>();
        queue.add(new Coords(r,c));

        while (!queue.isEmpty()) {
            Coords next = queue.removeFirst();
            if (next.row >= 0 && next.row < pcb.size() && next.column >= 0 && next.column < pcb.getFirst().length() &&
                    getPcbCharAt(pcb, next.row(), next.column()) == '.' && shape.add(next)) {
                checked[next.row][next.column] = true;
                minR = Math.min(minR, next.row);
                maxR = Math.max(maxR, next.row);
                minC = Math.min(minC, next.column);
                maxC = Math.max(maxC, next.column);
                for (Direction d : Direction.values()) {
                    queue.add(new Coords(next.row + d.offset.row, next.column + d.offset.column));
                }
            }
        }

        Island island = new Island(pcb, shape, minR, maxR, minC, maxC);
        for (String l : island.board) {
            System.out.println(l);
        }
        return island;
    }

}
