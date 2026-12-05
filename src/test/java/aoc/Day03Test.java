package aoc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.aggregator.ArgumentsAccessor;
import org.junit.jupiter.params.provider.ValueSource;

class Day03Test {
  private static final int DAY_NUM = 3;
  private final Day day = new Day03();

  private List<String> example(int part, int example) {
    Path path = Input.example(DAY_NUM, part, example);
    assumeTrue(Files.exists(path), path + " not found - skipping");
    return Input.lines(path);
  }

  @SuppressWarnings("JUnitMalformedDeclaration")
  @ParameterizedTest(name = "example {index}")
  @ValueSource(strings = {"1", "1", "1", "1", "2", "2", "2", "2", "5", "30"})
  void part1Example(String expected, ArgumentsAccessor args) {
      int n = args.getInvocationIndex();
      assertEquals(expected, day.part1(example(1, n))); // replace with the example answer
  }

  @SuppressWarnings("JUnitMalformedDeclaration")
  @ParameterizedTest(name = "example {index}")
  @ValueSource(strings = {"1", "1", "1", "1", "6", "6", "5", "196"})
  void part2Example(String expected, ArgumentsAccessor args) {
    int n = args.getInvocationIndex();
    assertEquals(expected, day.part2(example(2,n))); // replace with the example answer
  }
}
