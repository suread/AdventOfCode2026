package aoc;

import java.util.*;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Day05 implements Day {

    private int append(int A, int display) {
        return display * 10 + A;
    }
    private int multiply(int A, int display) {
        return display * A;
    }
    private int divide(int A, int display) {
        return display / A;
    }
    private int digitSwap(int A, int B, int display) {
        return Integer.parseInt(Integer.toString(display).replace((char)('0'+A), (char)('0'+B)));
    }
    private int octal(int display) {
        return Integer.parseInt(Integer.toString(display, 8));
    }
    private int backspace(int display) {
        return display / 10;
    }

    private List<Function<Integer, Integer>> parseFunctionList(String functionString) {
        List<Function<Integer, Integer>> functions = new ArrayList<>();

        Pattern append = Pattern.compile("\\[(\\d)]");
        Pattern multiply = Pattern.compile("\\[\\*(\\d)]");
        Pattern divide = Pattern.compile("\\[/(\\d)]");
        Pattern digitSwap = Pattern.compile("\\[(\\d)->(\\d)]");
        Matcher m;

        for (String func: functionString.split(" ")) {
            if ((m = append.matcher(func)).matches()) {
                int a = Integer.parseInt(m.group(1));
                functions.add(x -> append(a, x));
            }
            if ((m = multiply.matcher(func)).matches()) {
                int a = Integer.parseInt(m.group(1));
                functions.add(x -> multiply(a, x));
            }
            if ((m = divide.matcher(func)).matches()) {
                int a = Integer.parseInt(m.group(1));
                functions.add(x -> divide(a, x));
            }
            if ((m = digitSwap.matcher(func)).matches()) {
                int a = Integer.parseInt(m.group(1));
                int b = Integer.parseInt(m.group(2));
                functions.add(x -> digitSwap(a, b, x));
            }
            if (func.equals("[oct]")) {
                functions.add(this::octal);
            }
            if (func.equals("[bksp]")) {
                functions.add(this::backspace);
            }
        }

        return functions;
    }

    @Override
    public String part1(List<String> lines) {
        Set<Integer> numbers = new HashSet<>();
        List<Function<Integer, Integer>> functions = parseFunctionList(lines.getFirst());

        // do nothing function - we want to make sure that we can have fewer than 3 button presses!
        functions.add(x -> x);

        for (Function<Integer, Integer> func1 : functions) {
            for (Function<Integer, Integer> func2 : functions) {
                for (Function<Integer, Integer> func3 : functions) {
                    numbers.add(func1.apply(func2.apply(func3.apply(0))));
                }

            }

        }
        return Integer.toString(numbers.stream().mapToInt(Integer::intValue).sum());
    }

    private void nextStep(int display, List<Function<Integer, Integer>> functions, Set<Integer> numbers) {
        for (Function<Integer, Integer> func : functions) {
            int n = (func.apply(display));
            if (numbers.contains(n) || n > 9999) continue;
            numbers.add(n);
            nextStep(n, functions, numbers);
        }
    }

    @Override
    public String part2(List<String> lines) {
        Set<Integer> numbers = new HashSet<>();
        List<Function<Integer, Integer>> functions = parseFunctionList(lines.getFirst());

        nextStep(0, functions, numbers);

        return Integer.toString(numbers.stream().mapToInt(Integer::intValue).sum());
    }
}
