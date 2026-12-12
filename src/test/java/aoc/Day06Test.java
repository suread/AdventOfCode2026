package aoc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

class Day06Test {
    private static final int DAY_NUM = 6;
    private final Day day = new Day06();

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
        assertEquals("6", day.part1(example())); // replace with the example answer
    }

    @Test
    void part2Example() {
        assertEquals("12,22", day.part2(example())); // replace with the example answer
    }
}
