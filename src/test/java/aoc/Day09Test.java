package aoc;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class Day09Test {
    private static final int DAY_NUM = 9;
    private final Day day = new Day09();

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
        assertEquals("1853455", day.part1(example())); // replace with the example answer
    }

    @Test
    void part2Example() {
        assertEquals("2663193", day.part2(example())); // replace with the example answer
    }

    @Test
    void testClosedLoop() {
        Day09 day09 = new Day09();
        List<String> completeLoop1 = new ArrayList<>(Arrays.asList(
                "F-7",
                "|#|",
                "L-J"
        ));
        List<String> completeLoop2 = new ArrayList<>(Arrays.asList(
                "F-7#F7",
                "L7|FJ|",
                "FJLJFJ",
                "L7F7L7",
                "FJ|L7|",
                "L-J#LJ"
        ));
        List<String> completeLoop3 = new ArrayList<>(Arrays.asList(
                "F7F-7F7F-7",
                "|||FJ||L7|",
                "||||FJL-J|",
                "|LJLJF---J",
                "L--7#L---7",
                "F--JF-7F7|",
                "|F7#L7||||",
                "|||F7|LJLJ",
                "|||||L---7",
                "LJLJL----J"
        ));
//        assertTrue(day09.checkClosedLoop(completeLoop1));
//        assertTrue(day09.checkClosedLoop(completeLoop2));
//        assertTrue(day09.checkClosedLoop(completeLoop3));
    }

/*
    @Test
    void testBuildIslands() {
        Day09 day09 = new Day09();
        List <String> pcb = Input.lines(Input.puzzle(9));
        day09.setConstrained(pcb);
        Day09.buildIslands(pcb);
    }
*/
}
