package aoc;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Day06 implements Day {

    private List<List<Integer>> connections;
            ;
    private boolean[] placed;
    private int[][] grid;

    // record all the connections from each light (input only has each connection once, we want to reference from both ends
    private void buildConnections(List<String> lines) {
        connections = new ArrayList<>();

        // maximum number in final input is 2026
        for (int i = 0; i < 2027; i++) {
            connections.add(new ArrayList<>());
        }
        for (String line : lines) {
            String[] split1 = line.split("-");
            int left = Integer.parseInt(split1[0]);
            List<Integer> right = Arrays.stream(split1[1].split(","))
                    .map(Integer::parseInt)
                    .toList();
            connections.get(left).addAll(right);
            for (Integer i : right) {
                connections.get(i).add(left);
            }
        }

    }

    private void buildGrid(int corner, int startDirection) {
        int gridSize = gridSize();

        placed = new boolean[2027];
        grid = new int[gridSize][gridSize];
        for (int[] row : grid) {
            Arrays.fill(row, -1);
        }

        // start the top row
        grid[0][0] = corner;
        placed[corner] = true;
        grid[1][0] = connections.get(corner).get(startDirection);
        placed[connections.get(corner).get(startDirection)] = true;

        // complete the top row
        for (int i = 2; i < grid.length; i++) {
            for (int j = 0; j < connections.get(grid[i-1][0]).size(); j++) {
                int testNext = connections.get(grid[i-1][0]).get(j);
                if (isUnplacedOuterLight(testNext)) {
                    grid[i][0] = testNext;
                    placed[testNext] = true;
                }
            }
        }

        for (int y = 1; y < grid.length; y++) {
            // first we need the edge
            for (int j = 0; j < connections.get(grid[0][y-1]).size(); j++) {
                int testNext = connections.get(grid[0][y-1]).get(j);
                if (isUnplacedOuterLight(testNext)) {
                    grid[0][y] = testNext;
                    placed[testNext] = true;
                }
            }
            // now we find the rest from 2 matches
            for (int x = 1; x < grid.length; x++) {
                for (int j = 0; j < connections.get(grid[x][y-1]).size(); j++) {
                    int testNext = connections.get(grid[x][y-1]).get(j);
                    if (connections.get(grid[x-1][y]).contains(testNext) && !placed[testNext]) {
                        grid[x][y] = testNext;
                        placed[testNext] = true;
                    }
                }
            }
        }

    }

    private int gridSize() {
        int numLights = 0;
        for (List<Integer> connection : connections) {
            if (!connection.isEmpty()) {
                numLights++;
            }
        }
        return (int) Math.sqrt(numLights);
    }

    // find a corner, any corner
    private int getCorner() {
        for (int i = 0; i < connections.size(); i++) {
            if (connections.get(i).size() == 2) {
                return i;                }
        }
        return -1; // never reached as AoC gives reliable input
    }

    private int[] getAllCorners() {
        int[] corners = new int[4];
        int cornerCount = 0;
        for (int i = 0; i < connections.size(); i++) {
            if (connections.get(i).size() == 2) {
                corners[cornerCount] = i;
                cornerCount++;
            }
        }

        return corners;
    }

    private int[] findIdInGrid(int id) {
        for (int x = 0; x < grid.length; x++) {
            for (int y = 0; y < grid.length; y++) {
                if (grid[x][y] == id) {
                    return new int[] {x, y};
                }
            }
        }
        return new int[] {0};
    }

    // looks for unplaced edge/corner
    private boolean isUnplacedOuterLight(int id) {
        return (connections.get(id).size() <= 3 && !placed[id]);
    }

    private int getCentreLight() {
        int gridSize = gridSize();
        return grid[gridSize/2][gridSize/2];
    }

    @Override
    public String part1(List<String> lines) {

        buildConnections(lines);

        buildGrid(getCorner(), 0);

        return Integer.toString(getCentreLight());
    }

    @Override
    public String part2(List<String> lines) {
        int[] locId1 = {47, 30};
        int[] locId2 = {29, 59};
        int[] locId3 = {56, 35};

        /*
        // values for example/test are totally different - also need to search for light index 7
        int[] locId1 = {11,20};
        int[] locId2 = {10,22};
        int[] locId3 = {12,20};
         */

        buildConnections(lines);

        int[] corners = getAllCorners();

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 2; j++) {
                buildGrid(corners[i], j);
                int[] testId1 = findIdInGrid(1);
                int[] testId2 = findIdInGrid(2);
                int[] testId3 = findIdInGrid(3);
                int testDiffX = testId1[0] - locId1[0];
                int testDiffY = testId1[1] - locId1[1];

                if (testId2[0] - locId2[0] == testDiffX && testId3[0] - locId3[0] == testDiffX
                        && testId2[1] - locId2[1] == testDiffY && testId3[1] - locId3[1] == testDiffY) {
                    int[] loc2026 = findIdInGrid(2026);
                    return (loc2026[0] - testDiffX) + "," + (loc2026[1] - testDiffY);
                }
            }
        }



        return "FAILED";
    }
}
