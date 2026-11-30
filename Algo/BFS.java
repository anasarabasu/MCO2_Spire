package Algo;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import Tools.LinkedList;
import Tools.ListNode;
import Tools.Node;
import Tools.NodeType;
import Tools.Queue;


public class BFS {


    public enum Goal {

        MOST_TREASURE(NodeType.TREASURE, true),
        MOST_MYSTERY(NodeType.MYSTERY, true),
        SAFEST(NodeType.ENEMY, false),
        MOST_DANGEROUS(NodeType.ENEMY, true);

        private final NodeType target;
        private final boolean maximize;

        Goal(NodeType target, boolean maximize) {
            this.target = target;
            this.maximize = maximize;
        }

        private int points(Node node) {return node.getType() == target ? 1 : 0;}

        private boolean isBetter(int a, int b) {return maximize ? a > b : a < b;}

    }


    public static class Result {

        private final Goal goal;
        private final List<Node> path;
        private final int count;
        private final long elapsedNanos;

        private Result(Goal goal, List<Node> path, int count, long elapsedNanos) {
            this.goal = goal;
            this.path = path;
            this.count = count;
            this.elapsedNanos = elapsedNanos;
        }

        public List<Node> getPath() {return path;}
        public int getCount() {return count;}
        public double getElapsedMillis() {return elapsedNanos / 1_000_000.0;}


        @Override
        public String toString() {
            StringBuilder text = new StringBuilder();
            text.append(goal).append(": ").append(count).append(' ').append(goal.target).append(" node(s)\nRoute: ");

            for(int i = 0; i < path.size(); i++) {
                if(i > 0) text.append(" -> ");
                text.append(path.get(i));
            }

            return text.toString();
        }

    }



    public static Map<Goal, Result> findAll(Node[][] grid, Map<Node, LinkedList> edges) {

        Map<Goal, Result> results = new LinkedHashMap<>();
        for(Goal goal : Goal.values()) results.put(goal, find(grid, edges, goal));

        return results;

    }


    public static Result find(Node[][] grid, Map<Node, LinkedList> edges, Goal goal) {

        long start = System.nanoTime();

        Map<Node, Integer> score = new IdentityHashMap<>();
        Map<Node, Node> previous = new IdentityHashMap<>();

        Queue queue = new Queue(grid.length * grid[0].length);

        for(Node node : grid[0]) {
            if(node != null) {
                score.put(node, goal.points(node));
                queue.enqueue(node);
            }
        }

        Node bestEnd = null;


        while(!queue.isEmpty()) {
            Node current = queue.dequeue();

            if(current.getRow() == grid.length - 1) {
                if(bestEnd == null || goal.isBetter(score.get(current), score.get(bestEnd)))
                    bestEnd = current;
                continue;
            }

            LinkedList neighbors = edges.get(current);
            if(neighbors == null)
                continue;


            for(ListNode edge = neighbors.getHead(); edge != null; edge = edge.getNext()) {
                Node child = edge.getData();
                int candidate = score.get(current) + goal.points(child);
                boolean discovered = score.containsKey(child);

                if(!discovered || goal.isBetter(candidate, score.get(child))) {
                    score.put(child, candidate);
                    previous.put(child, current);
                }

                if(!discovered)
                    queue.enqueue(child);
            }
        }


        List<Node> path = new ArrayList<>();
        for(Node node = bestEnd; node != null; node = previous.get(node))
            path.add(0, node);

        int count = bestEnd == null ? 0 : score.get(bestEnd);

        return new Result(goal, path, count, System.nanoTime() - start);

    }

}
