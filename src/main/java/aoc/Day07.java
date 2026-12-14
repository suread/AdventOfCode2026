package aoc;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Day07 implements Day {

    private enum InstructionType {
        AT,
        FROM,
        BETWEEN
    }
    private record Instruction(InstructionType type, String subject, List<String> references, int[] XY) {
        boolean isSubject(String s) {
            return (Objects.equals(s, subject));
        }
    }

    //    e.g. A is at 10606,13707
    static final Pattern AT = Pattern.compile("(?<subject>[A-Z]+) is at (?<x>[+-]?\\d+),(?<y>[+-]?\\d+)");
    //    e.g. B is +17,-161 from A
    static final Pattern FROM = Pattern.compile("(?<subject>[A-Z]+) is (?<dx>[+-]?\\d+),(?<dy>[+-]?\\d+) from (?<object>[A-Z]+)");
    //    e.g. SHOVEL is between F and C
    static final Pattern BETWEEN = Pattern.compile("(?<subject>[A-Z]+) is between (?<point1>[A-Z]+) and (?<point2>[A-Z]+)");

    private int[] findCoords(String point, Map<String, int[]> coordList, Map<String, List<Integer>> locationToInstruction,
                             List<Instruction> instructionList) {
        if (coordList.get(point) != null) {
            return coordList.get(point);
        }
        for (int instrNumber : locationToInstruction.get(point)) {
            Instruction instr = instructionList.get(instrNumber);
            if (instr.isSubject(point)) {
                if (instr.type == InstructionType.AT) {
                    coordList.put(point, instr.XY);
                    return instr.XY;
                }
                if (instr.type == InstructionType.FROM) {
                    int[] xy = findCoords(instr.references.getFirst(), coordList, locationToInstruction, instructionList);
                    int[] newXY = { xy[0] + instr.XY[0], xy[1] + instr.XY[1]};
                    coordList.put(point, newXY);
                    return newXY;
                }
                if (instr.type == InstructionType.BETWEEN) {
                    int[] p1 = findCoords(instr.references.getFirst(), coordList, locationToInstruction, instructionList);
                    int[] p2 = findCoords(instr.references.get(1), coordList, locationToInstruction, instructionList);
                    // error finding "B"
                    int[] xy = {(p1[0] + p2[0]) / 2, (p1[1] + p2[1]) / 2};

                    coordList.put(point, xy);
                    return xy;
                }

            }
        }

        System.out.println("Coords cannot be found");
        return new int[] {0,0};
    }

    private void parseInput(List<String> lines,
                            Map<String, List<Integer>> locationToInstruction,
                            List<Instruction> instructionList
    ) {
        for (String line : lines) {
            Instruction instr = parseLine(line);
            instructionList.add(instr);
            locationToInstruction.computeIfAbsent(instr.subject, k -> new ArrayList<>()).add(instructionList.size() - 1);
            for (String point : instr.references()) {
                locationToInstruction.computeIfAbsent(point, k -> new ArrayList<>()).add(instructionList.size() - 1);
            }
        }
    }

    private Instruction parseLine(String line) {
        Instruction instr;
        Matcher m;
        if ((m = AT.matcher(line)).matches()) {
            instr = new Instruction(InstructionType.AT,
                    m.group("subject"),
                    new ArrayList<>(),
                    new int[] {Integer.parseInt(m.group("x")), Integer.parseInt(m.group("y"))} );
        } else if ((m = FROM.matcher(line)).matches()) {
            instr = new Instruction(InstructionType.FROM,
                    m.group("subject"),
                    new ArrayList<>(List.of(m.group("object"))),
                    new int[] {Integer.parseInt(m.group("dx")), Integer.parseInt(m.group("dy"))} );
        } else if ((m = BETWEEN.matcher(line)).matches()) {
            instr = new Instruction(InstructionType.BETWEEN,
                    m.group("subject"),
                    new ArrayList<>(List.of(m.group("point1"), m.group("point2"))),
                    new int[] {} );
        } else {
            return null;
        }
        return instr;
    }

    private static long gcd(long a, long b) {
        if (b == 0) return a;
        return gcd(b, a % b);
    }

    @Override
    public String part1(List<String> lines) {
        HashMap<String, List<Integer>> locationToInstruction = new HashMap<>();
        ArrayList<Instruction> instructionList = new ArrayList<>();

        parseInput(lines, locationToInstruction, instructionList);

        HashMap<String, int[]> coordList = new HashMap<>();
        int[] shovel = findCoords("SHOVEL", coordList, locationToInstruction, instructionList);
        return shovel[0] + "," + shovel[1];
    }

    @Override
    public String part2(List<String> lines) {
        String target = "X";
        List<Instruction> instructions = parseInstructions(lines);
        Map<String, Integer> index = buildIndex(instructions);
        long[][] matrix = buildMatrix(instructions, index);
        eliminate(matrix, index.size());
        return readCoords(matrix, index, target);
    }

    private static Map<String, Integer> buildIndex(List<Instruction> instructions) {
        // map points to index/column number
        Map<String, Integer> index = new LinkedHashMap<>();

        for (Instruction instr : instructions) {
            index.computeIfAbsent(instr.subject(), k -> index.size());

            for (String point : instr.references()) {
                index.computeIfAbsent(point, k -> index.size());
            }
        }
        return index;
    }

    private List<Instruction> parseInstructions(List<String> lines) {
        return lines.stream().map(this::parseLine).toList();
    }

    private static String readCoords(long[][] matrix, Map<String, Integer> index, String target) {
        // now at last we can find the value of the coordinates!
        int colNum = index.get(target);
        int numPoints = matrix[0].length - 2; // last 2 columns are x,y - hopefully the coordinates.

        int rowNum = -1;

        for (int r = 0; r < matrix.length; r++) {
            if (matrix[r][colNum] == 0) continue;
            if (rowNum != -1) throw new IllegalStateException((target + " is not a pivot - has a value in multiple rows"));
            rowNum = r;
        }
        if (rowNum == -1) throw new IllegalStateException((target + " is not found in any row"));

        // row as a solution needs to contain 0 for all columns except target
        for (int c = 0; c < numPoints; c++) {
            if (c != colNum && matrix[rowNum][c] != 0) {
                throw new IllegalStateException(target + " depends on other unsolved points");
            }
        }

        // to work with integers, we accepted potential for pivot values other than 1 - check and deal
        long pivotValue = matrix[rowNum][colNum];
        long x = matrix[rowNum][numPoints];
        long y = matrix[rowNum][numPoints + 1];
        if (x % pivotValue != 0 || y % pivotValue != 0) {
            throw new IllegalStateException(target + " is not an integer: " + x + "," + y + " / " + pivotValue);
        }
        return (x / pivotValue) + "," + (y / pivotValue);
    }

    private static long[][] buildMatrix(List<Instruction> instructions, Map<String, Integer> index) {
        int numInstr = instructions.size();
        int numPoints = index.size();

        long[][] matrix = new long[numInstr][numPoints + 2];

        for (int i = 0; i < instructions.size(); i++) {
            addInstructionToMatrix(instructions.get(i), matrix[i], index);
        }

        return matrix;
    }

    private static void eliminate(long[][] matrix, int numPoints) {
        int pivotRow = 0;

        // find row to use at pivot row in next populated column and put it in the right position in matrix
        for (int pivotColumn = 0; pivotColumn < numPoints && pivotRow < matrix.length; pivotColumn++) {
            int found = findPivotRow(matrix, pivotRow, pivotColumn);
            if (found == -1) continue; // all values in this column are 0 = try the next

            // swap pivot row into place
            long[] temp = matrix[pivotRow];
            matrix[pivotRow] = matrix[found];
            matrix[found] = temp;

            clearColumn(matrix, pivotRow, pivotColumn);
            pivotRow++;

        }
    }

    private static int findPivotRow(long[][] matrix, int pivotRow, int pivotColumn) {
        for (int i = pivotRow; i < matrix.length; i++) {
            if (matrix[i][pivotColumn] != 0) {
                return i;
            }
        }
        return -1;
    }

    // use pivot row to remove all other non-zero values in pivotColumn
    private static void clearColumn(long[][] matrix, int pivotRow, int pivotColumn) {
        long pivotValue = matrix[pivotRow][pivotColumn];
        for (int i = 0; i < matrix.length; i++) {
            if (i == pivotRow || matrix[i][pivotColumn] == 0) {
                continue;
            }
            long pivotColumnValue = matrix[i][pivotColumn];
            for (int j = 0; j < matrix[i].length; j++) {
                matrix[i][j] = Math.subtractExact(Math.multiplyExact(matrix[i][j], pivotValue),
                                                  Math.multiplyExact(matrix[pivotRow][j], pivotColumnValue));
            }

            simplifyRow(matrix[i]);
        }
    }

    private static void addInstructionToMatrix(Instruction instr, long[] row, Map<String, Integer> index) {
        int xCol = row.length - 2;
        int yCol = row.length - 1;
        switch (instr.type()) {
            case AT -> {
                row[index.get(instr.subject())] = 1;
                row[xCol] = instr.XY()[0];
                row[yCol] = instr.XY()[1];
            }
            case FROM -> {
                row[index.get(instr.subject())] = 1;
                row[index.get(instr.references().getFirst())] = -1;
                row[xCol] = instr.XY()[0];
                row[yCol] = instr.XY()[1];
            }
            case BETWEEN -> {
                row[index.get(instr.subject())] = 2;
                // amend values instead of set in case ever an input e.g. A is between B and B
                row[index.get(instr.references().getFirst())] -= 1;
                row[index.get(instr.references().get(1))] -= 1;
            }
        }
    }

    private static void simplifyRow(long[] row) {
        // reduce magnitude of values where possible while still retaining integers (divide by gcd)
        long res = row[0];
        for (int j = 1; j < row.length; j++) {
            res = gcd(res, row[j]);
        }
        if (res != 0 && res != 1) {
            for (int j = 0; j < row.length; j++) {
                row[j] /= res;
            }
        }
    }
}
