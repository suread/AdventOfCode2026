package aoc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class Day05Test {
    private static final int DAY_NUM = 5;
    private final Day day = new Day05();

    private List<String> example() {
        Path path = Input.example(DAY_NUM);
        assumeTrue(Files.exists(path), path + " not found - skipping");
        return Input.lines(path);
    }

    private List<String> example(int part) {
        Path path = Input.example(DAY_NUM, part);
        assumeTrue(Files.exists(path), path + " not found - skipping");
        return Input.lines(path);
    }

    private List<String> example(int part, int example) {
        Path path = Input.example(DAY_NUM, part, example);
        assumeTrue(Files.exists(path), path + " not found - skipping");
        return Input.lines(path);
    }

    @Test
    void part1Example() {
        assertEquals("4268", day.part1(example(1, 1))); // replace with the example answer
    }

    @Test
    void part2Example() {
        assertEquals("35332647", day.part2(example(1, 1))); // replace with the example answer
    }

    @Test
    void part2Debug() {
        assertEquals("11106", day.part2(new ArrayList<>(List.of("[9]")))); // replace with the example answer
    }
}
