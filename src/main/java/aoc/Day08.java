package aoc;

import java.util.List;

public class Day08 implements Day {
    @Override
    public String part1(List<String> lines) {
        String seed = lines.getFirst().split(": ")[1];
        int start = Integer.parseInt(lines.get(1).split(": ")[1]);
        int length = Integer.parseInt(lines.get(2).split(": ")[1]);

        StringBuilder extended = new StringBuilder(seed);
        int step = 0;

        while (extended.length() < start + length) {
            StringBuilder addition = new StringBuilder(extended.substring(step, step * 2 + 1)).reverse();
            extended.append(addition);
            step++;
        }
        return extended.substring(start - 1, start + length - 1);
    }

    private static long smallestNWithTnAtLeast(long m) {
        long n = (long) Math.ceil((-1 + Math.sqrt(1.0 + 8.0 * m)) / 2.0);

        // Floating-point safeguards
        while (n > 0 && (n - 1) * n / 2 >= m) n--;    // n-1 already reaches m
        while (n * (n + 1) / 2 < m) n++;              // n falls short of m
        return n;
    }

    @Override
    public String part2(List<String> lines) {
        String seed = lines.getFirst().split(": ")[1];
        int s = seed.length();
        long start = 100000000000000L + Integer.parseInt(lines.get(1).split(": ")[1]);
        int length = Integer.parseInt(lines.get(2).split(": ")[1]);

        String pw = "";

        for (long i = start; i < start + length; i++) {
            long prev = i;
            System.out.print("Start: " + i);
            while (prev > s) {
                long n = smallestNWithTnAtLeast(prev - s);
                prev = s - prev + 2 * n + (n * (n - 1) / 2);
                System.out.print((" gen step: " + n + " from char: " + prev));
            }
            pw += seed.charAt((int) prev-1);
            System.out.println();

        }
        return pw;
    }
}

/*
Seed: abcde
Password start: 60
Password length: 8


100000000000000L + 1268

+1
+2
+3

rolling start - needs to be a long


triangular numbers = (n2 + n) / 2

*/
