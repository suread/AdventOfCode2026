package aoc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

class Day02Test {
    private static final int DAY_NUM = 2;
    private final Day day = new Day02();

    private List<String> example(int part) {
        Path path = Input.example(DAY_NUM, part);
        assumeTrue(Files.exists(path), path + " not found - skipping");
        return Input.lines(path);
    }

    @Test
    void part1Example() {
        assertEquals("16,11,30,35", day.part1(example(1))); // replace with the example answer
    }

    @Test
    void part2Example() {
        assertEquals("32,33,55,103", day.part2(example(2))); // replace with the example answer
    }
}
