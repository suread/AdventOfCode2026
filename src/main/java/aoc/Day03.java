package aoc;

import java.util.List;

public class Day03 implements Day {
    @Override
    public String part1(List<String> lines) {
        int squares = 0;
        for (int l = 0; l < lines.size(); l++) {
            String line = lines.get(l);
            for (int c = 0; c < line.length(); c++) {
                if (line.charAt(c) == '#') {
                    int loopMax = Math.min(lines.size() - l, line.length() - c);
                    for (int sq = 1; sq < loopMax; sq++) {
                        if (line.charAt(c + sq) == '#' &&
                                lines.get(l + sq).charAt(c) == '#' &&
                                lines.get(l + sq).charAt(c + sq) == '#') {
                            squares++;
                        }
                    }
                }
            }
        }
        return Integer.toString(squares);
    }

    @Override
    public String part2(List<String> lines) {
        // we can assume input is square - checked for all examples and final input
        int sqSize = lines.size();
        int squares = 0;
        for (int l = 0; l < sqSize; l++) {
            String line = lines.get(l);
            for (int c = 0; c < sqSize; c++) {
                if (line.charAt(c) == '#') {
                    for (int s1 = 1; s1 < sqSize; s1++) {
                        // start coord: always highest, if tie, will be leftmost - this makes sure no repeated squares
                        for (int s2 = 1; s2 < s1; s2++) {
                            // rotated (0-45) clockwise
                            if (c - s2 >= 0 && l + s1 + s2 < sqSize && c + s1 < sqSize &&
                                    lines.get(l + s2).charAt(c + s1) == '#' &&
                                    lines.get(l + s1).charAt(c - s2) == '#' &&
                                    lines.get(l + s1 + s2).charAt(c + s1 - s2) == '#') {
                                squares++;
                            }
                            // rotated (45-90) anti-clockwise
                            if (c - s1 >= 0 && l + s1 + s2 < sqSize && c + s2 < sqSize &&
                                    lines.get(l + s1).charAt(c + s2) == '#' &&
                                    lines.get(l + s2).charAt(c - s1) == '#' &&
                                    lines.get(l + s2 + s1).charAt(c + s2 - s1) == '#') {
                                squares++;
                            }
                        }
                        // rotation of 45 degrees is special case
                        if (c - s1 >= 0 && l + 2 * s1 < sqSize && c + s1 < sqSize &&
                                lines.get(l + s1).charAt(c + s1) == '#' &&
                                lines.get(l + s1).charAt(c - s1) == '#' &&
                                lines.get(l + 2 * s1).charAt(c) == '#') {
                            squares++;
                        }
                        // no rotation is special case
                        if (c + s1 < sqSize && l + s1 < sqSize &&
                                line.charAt(c + s1) == '#' &&
                                lines.get(l + s1).charAt(c) == '#' &&
                                lines.get(l + s1).charAt(c + s1) == '#') {
                            squares++;
                        }

                    }
                }
            }
        }
        return Integer.toString(squares);
    }
}
