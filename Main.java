import java.util.Map;

import Algo.BFS;
import Algo.DFS;
import Algo.MapGen;
import Tools.LinkedList;
import Tools.Node;

public class Main {

    public static void main(String[] args) {

        MapGen map = new MapGen();
        map.generateMap();

        Node[][] grid = map.getGrid();
        Map<Node, LinkedList> edges = map.getEdges();

        System.out.println("\n--------------------------------------\n\nDFS STATS\n");
        for(DFS.Result result : DFS.findAll(grid, edges).values()) {
            map.printPath(result.getPath());
            System.out.println(result);
            System.out.printf(
                "Time: %.6f ms%n%n",
                result.getElapsedMillis()
            );
        }
        System.out.println("--------------------------------------");
        System.out.println("--------------------------------------\n\nBFS STATS\n");
        for(BFS.Result result : BFS.findAll(grid, edges).values()) {
        map.printPath(result.getPath());
        System.out.println(result);
        System.out.printf(
            "Time: %.6f ms%n%n", 
            result.getElapsedMillis());
}

    }

}
