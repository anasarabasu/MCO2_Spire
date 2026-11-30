package Algo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import Tools.LinkedList;
import Tools.ListNode;
import Tools.Node;
import Tools.NodeType;


public class DFS {

    public enum Objective {
        MOST_TREASURE,
        MOST_MYSTERY,
        SAFEST,
        MOST_DANGEROUS
    }

      // result for a single objective
    public static final class Result {
        private final Objective objective;
        private final List<Node> path;
        private final int count;
        private final double elapsedMillis;

        private Result(Objective objective, List<Node> path,
                       int count, double elapsedMillis) {
            this.objective = objective;
            this.path = Collections.unmodifiableList(new ArrayList<>(path));
            this.count = count;
            this.elapsedMillis = elapsedMillis;
        }
        
        public Objective getObjective() { return objective; }
        public List<Node> getPath() { return path; }
        public int getCount() { return count; }
        public double getElapsedMillis() { return elapsedMillis; }
        public boolean hasRoute() { return !path.isEmpty(); }

        @Override
        public String toString() {
            if (!hasRoute()) {
                return objective + ": no valid start-to-end route";
            }
            StringBuilder result = new StringBuilder();
            for (int i = 0; i < path.size(); i++) {
                if (i > 0) result.append(" -> ");
                result.append(path.get(i));
            }
            return objective + " (count=" + count + "): \n" + result;
        }
    }

    private static final class PathScore {
        final int score;
        final List<Node> path;

        PathScore(int score, List<Node> path) {
            this.score = score;
            this.path = path;
        }
    }
    
    public static Result findBest(Node[][] grid, Map<Node, LinkedList> edges,
                                  Objective objective) {
        if (grid == null || grid.length == 0 || edges == null || objective == null) {
            throw new IllegalArgumentException("Grid, connections, and objective are required.");
        }

        long startTime = System.nanoTime();
        int lastRow = grid.length - 1;

        Map<Node, Integer> rowOf = new IdentityHashMap<>();
        for (int row = 0; row < grid.length; row++) {
            if (grid[row] == null) continue;
            for (Node node : grid[row]) {
                if (node != null) rowOf.put(node, row);
            }
        }

        Map<Node, PathScore> memo = new IdentityHashMap<>();
        PathScore best = null;

        if (grid[0] != null) {
            for (Node start : grid[0]) {
                if (start == null) continue;
                PathScore candidate = dfs(start, objective, edges, rowOf,
                                          lastRow, memo);
                if (candidate != null &&
                    (best == null || candidate.score > best.score)) {
                    best = candidate;
                }
            }
        }

        double millis = (System.nanoTime() - startTime) / 1_000_000.0;
        if (best == null) {
            return new Result(objective, Collections.emptyList(), -1, millis);
        }

        int count = (objective == Objective.SAFEST) ? -best.score : best.score;
        return new Result(objective, best.path, count, millis);
    }

    // find all four routes
    public static Map<Objective, Result> findAll(Node[][] grid,
                                                   Map<Node, LinkedList> edges) {
        Map<Objective, Result> results = new EnumMap<>(Objective.class);
        for (Objective objective : Objective.values()) {
            results.put(objective, findBest(grid, edges, objective));
        }
        return results;
    }

    // explore successors recursively and keep the highest-scoring full route
    private static PathScore dfs(Node current, Objective objective,
                                 Map<Node, LinkedList> edges,
                                 Map<Node, Integer> rowOf, int lastRow,
                                 Map<Node, PathScore> memo) {
        if (memo.containsKey(current)) return memo.get(current);

        Integer currentRow = rowOf.get(current);
        if (currentRow == null) return null;

        if (currentRow == lastRow) {
            PathScore finish = new PathScore(score(current, objective),
                                             Collections.singletonList(current));
            memo.put(current, finish);
            return finish;
        }

        PathScore best = null;
        LinkedList neighbors = edges.get(current);
        if (neighbors != null) {
            for (ListNode link = neighbors.getHead(); link != null;
                 link = link.getNext()) {
                Node next = link.getData();
                Integer nextRow = rowOf.get(next);

                // prevent invalid/backward edges and cycles.
                if (nextRow == null || nextRow <= currentRow) continue;

                PathScore suffix = dfs(next, objective, edges, rowOf,
                                       lastRow, memo);
                if (suffix == null) continue;

                int totalScore = score(current, objective) + suffix.score;
                if (best == null || totalScore > best.score) {
                    List<Node> route = new ArrayList<>();
                    route.add(current);
                    route.addAll(suffix.path);
                    best = new PathScore(totalScore, route);
                }
            }
        }

        // remember both reachable and unreachable rooms.
        memo.put(current, best);
        return best;
    }

    // give one point for the target room type; negate enemies for SAFEST.
    private static int score(Node room, Objective objective) {
        NodeType type = room.getType();
        switch (objective) {
            case MOST_TREASURE:  return type == NodeType.TREASURE ? 1 : 0;
            case MOST_MYSTERY:   return type == NodeType.MYSTERY ? 1 : 0;
            case SAFEST:         return type == NodeType.ENEMY ? -1 : 0;
            case MOST_DANGEROUS: return type == NodeType.ENEMY ? 1 : 0;
            default: throw new IllegalArgumentException("Unknown objective");
        }
    }

    private static void addTestEdge(Map<Node, LinkedList> edges,
                                    Node from, Node to) {
        LinkedList list = edges.get(from);
        if (list == null) {
            list = new LinkedList();
            edges.put(from, list);
        }
        list.add(to);
    }

    // public static void main(String[] args) {
    //     Node[][] sample = new Node[4][2];
    //     Node start = new Node(0, 0, 0, NodeType.ENEMY);
    //     Node treasure = new Node(1, 1, 0, NodeType.TREASURE);
    //     Node enemy = new Node(2, 1, 1, NodeType.ENEMY);
    //     Node mystery = new Node(3, 2, 0, NodeType.MYSTERY);
    //     Node treasure2 = new Node(4, 2, 1, NodeType.TREASURE);
    //     Node end = new Node(5, 3, 0, NodeType.REST);

    //     sample[0][0] = start;
    //     sample[1][0] = treasure;
    //     sample[1][1] = enemy;
    //     sample[2][0] = mystery;
    //     sample[2][1] = treasure2;
    //     sample[3][0] = end;

    //     Map<Node, LinkedList> edges = new IdentityHashMap<>();
    //     addTestEdge(edges, start, treasure);
    //     addTestEdge(edges, start, enemy);
    //     addTestEdge(edges, treasure, mystery);
    //     addTestEdge(edges, treasure, treasure2);
    //     addTestEdge(edges, enemy, treasure2);
    //     addTestEdge(edges, mystery, end);
    //     addTestEdge(edges, treasure2, end);

    //     for (Result result : findAll(sample, edges).values()) {
    //         System.out.println(result);
    //         System.out.printf("Time: %.6f ms%n%n", result.getElapsedMillis());
    //     }
    // }
}
