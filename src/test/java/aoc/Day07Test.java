package aoc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class Day07Test {
    private static final int DAY_NUM = 7;
    private final Day day = new Day07();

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
        assertEquals("10185,13797", day.part1(example())); // replace with the example answer
    }

    @Test
    void part2Example() {
        assertEquals("10185,13797", day.part2(example())); // replace with the example answer
    }

@Test
    void part2NewTest() {

        List<String> all = example(2);
        int[] indices = {0,11,13,25,46,47,54,60,68,69,77,84,85,99,102,103,109,116,119,124,131,137,142,148,153,160,163,164,170,179,181,185,193,195,197,200,206,226,240,244,260,261,267,273,276,282,283,291,292,296,298,312,314,321,323,328,331,334,335,336,348,359,361,367,369,371,372,377,378,382,383,394,400,404,405,408,412,419,421,429,430,451,467,469,484,485,487,488,502,503,509,513,515,516,517,527,545,552,555,566,570,574,596,598,600,602,606,614,618,625,626,631,633,639,643,651,652,655,663,664,665,669,670,673,697,701,707,709,723,736,737,745,753,754,755,756,757,759,762,765,777,779,780,790};

        List<String> subset = new ArrayList<>();
        for (int index : indices) {
            subset.add(all.get(index));
        }

    System.out.println("Part 1 - whole input: " + day.part1(example(2)));
    System.out.println("Part 1 - subset: " + day.part1(subset));
    System.out.println("Part 2 - whole input: " + day.part2(example(2)));
    System.out.println("Part 2 - subset: " + day.part2(subset));

    assertEquals("TODO", "");
    }

}
