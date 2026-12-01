package aoc;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class Day01 implements Day {
    record IdCount(int id, int count) {}

    @Override
    public String part1(List<String> lines) {
        int[] productIDs = new int[1000];
        List<IdCount> ordered = new ArrayList<>();

        for (String idString : lines) {
            productIDs[Integer.parseInt(idString)]++;
        }

        for (int i = 0; i < 1000; i++) {
            if (productIDs[i] > 0) {
                ordered.add(new IdCount(i, productIDs[i]));
            }
        }

        ordered.sort(Comparator.comparingInt((IdCount a) -> a.count).reversed());

        return Integer.toString(ordered.get(0).id * ordered.get(1).id * ordered.get(2).id);
    }

    @Override
    public String part2(List<String> lines) {
        int[] productIDs = new int[1000];
        List<IdCount> ordered = new ArrayList<>();

        for (String idString : lines) {
            productIDs[Integer.parseInt(idString)]++;
        }

        for (int i = 0; i < 1000; i++) {
            if (productIDs[i] > 0) {
                ordered.add(new IdCount(i, productIDs[i]));
            }
        }

        ordered.sort(Comparator.comparingInt((IdCount a) -> a.count));

        return Integer.toString(ordered.get(0).id * ordered.get(1).id * ordered.get(2).id);
    }
}
