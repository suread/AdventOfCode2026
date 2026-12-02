package aoc;

import java.nio.charset.StandardCharsets;
import java.util.List;
import org.apache.commons.lang3.StringUtils;

public class Day02 implements Day {
    @Override
    public String part1(List<String> lines) {
        // make function able to process single line input (actual input) and multiline (multiple examples in puzzle text
        StringBuilder answer = new StringBuilder();
        int[] counts = new int[lines.size()];

        String waypoints = "roygbvroygbv";

        for (int i = 0; i < lines.size(); i++){
            char current = 'r';
            for (int j = 0; j < lines.get(i).length(); j++) {
                char next = lines.get(i).charAt(j);
                int startLoc = waypoints.indexOf(current);
                counts[i] += waypoints.substring(startLoc + 1).indexOf(next) + 1;
                current = next;

            }

        }

        // create string with the distances of all inputs in a single result
        for (int count : counts) {
            answer.append(count).append(',');
        }
        return answer.substring(0, answer.length()-1);
    }

    @Override
    public String part2(List<String> lines) {
        // make function able to process single line input (actual input) and multiline (multiple examples in puzzle text
        StringBuilder answer = new StringBuilder();
        int[] counts = new int[lines.size()];

        /*
        Add an r to start of input as we will always have an r (if we include the start position)
        Count the number of each letter - and add 6 * (count - 1) to running total
        If the letter occurs at least once, add it to a new string
        By going through the letters in the best order, the part 1 distance of the new string can be added to our running total.
         */

        String waypoints = "roygbvroygbv";
        String optimalOrder = "rvbgyo";

        for (int i = 0; i < lines.size(); i++){
            // add the r of the starting point to make the count of repeated letters straight forward
            String adjustedInput = "r" + lines.get(i);
            StringBuilder onceOnly = new StringBuilder();
            for (int j = 0; j < optimalOrder.length(); j++) {
                int numOccurrences = StringUtils.countMatches(adjustedInput, optimalOrder.charAt(j));
                if (numOccurrences > 0) {
                    onceOnly.append(optimalOrder.charAt(j));
                    counts[i] += 6 * (numOccurrences - 1);
                }
            }
            char current = 'r';
            for (int j = 1; j < onceOnly.length(); j++) {
                char next = onceOnly.charAt(j);
                int startLoc = waypoints.indexOf(current);
                counts[i] += waypoints.substring(startLoc + 1).indexOf(next) + 1;
                current = next;

            }
        }

        // create string with the distances of all inputs in a single result
        for (int count : counts) {
            answer.append(count).append(',');
        }
        return answer.substring(0, answer.length()-1);
    }
}
