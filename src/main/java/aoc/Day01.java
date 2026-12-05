package aoc;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Day01 implements Day {
    private static final int MAX_ID = 1000;

    private record IdCount(int id, int count) {}

    private String multiplyTopThreeIds(List<String> lines, Comparator<IdCount> comparator) {
        int[] productIDs = new int[MAX_ID];
        List<IdCount> ordered = new ArrayList<>();

        for (String idString : lines) {
            productIDs[Integer.parseInt(idString)]++;
        }

        for (int i = 0; i < MAX_ID; i++) {
            if (productIDs[i] > 0) {
                ordered.add(new IdCount(i, productIDs[i]));
            }
        }

        ordered.sort(comparator);

        return Integer.toString(ordered.get(0).id() * ordered.get(1).id() * ordered.get(2).id());
    }

    @Override
    public String part1(List<String> lines) {
        return multiplyTopThreeIds(lines, Comparator.comparingInt(IdCount::count).reversed());
    }

    @Override
    public String part2(List<String> lines) {
        return multiplyTopThreeIds(lines, Comparator.comparingInt(IdCount::count));
    }
}
