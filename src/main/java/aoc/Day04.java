package aoc;

import java.util.List;

public class Day04 implements Day {

    private int matchLength(String barcode) {
        boolean match = false;
        int length = 0;
        while (!match) {
            length++;
            match = true;
            String seq = barcode.substring(0, length);
            for (int i = 0; i < barcode.length(); i++) {
                if (barcode.charAt(i) == '?') continue;

                int seqPos = i % seq.length();
                if (seq.charAt(seqPos) == '?') {
                    seq = seq.substring(0, seqPos) + barcode.charAt(i) + seq.substring(seqPos + 1);
                    continue;
                }

                if (seq.charAt(seqPos) != barcode.charAt(i)) {
                    match = false;
                    break;
                }
            }
        }
        return length;
    }

    @Override
    public String part1(List<String> lines) {
        int total = 0;

        for (String barcode : lines) {
            total += matchLength(barcode);
        }
        return Integer.toString(total);
    }

    @Override
    public String part2(List<String> lines) {
        return Integer.toString(matchLength(String.join("", lines)));
    }
}
