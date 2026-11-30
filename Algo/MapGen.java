package Algo;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import Tools.LinkedList;
import Tools.ListNode;
import Tools.Node;
import Tools.NodeType;


public class MapGen {

    private int cols = 8;
    private int rows = 12;

    private Node[][] grid;
    public Node[][] getGrid() {return grid;}

    private Node[] nodes;

    private int nodeID = 0;
    private Random random;


    public MapGen() {

        grid = new Node[rows][cols];
        nodes = new Node[rows*cols];
        random = new Random();

    }
    

    public Map<Node, LinkedList> getEdges() {

        Map<Node, LinkedList> edges = new IdentityHashMap<>();

        for(Node node : nodes) {
            if(node == null) continue;

            LinkedList list = new LinkedList();
            ListNode current = node.getNeighbors().getHead();

            while(current != null) {
                list.add(current.getData());
                current = current.getNext();
            }

            edges.put(node, list);
        }

        return edges;

    }


    public void printPath(List<Node> path) {

        for(int row = 0; row < rows; row++) {
            System.out.print("|");

            for(int col = 0; col < cols; col++) {
                Node node = grid[row][col];

                if(node == null) System.out.print("      |");

                // the path™
                else if(path.contains(node)) System.out.print(String.format(" %02d", node.getId()) + " " + getSymbol(node.getType()) + " |");

                // not the path
                else System.out.print(" ---- |");
            }

            System.out.println();
        }

        System.out.println();


    }

    // --------------------

    public void generateMap() {

        generateFirstRow();
        for(int row = 1; row < rows; row++) generateNextRow(row);

        fixConsecutive();

        printMap();
        printAdjList();
        printAdjMatrix();

    }

    // --------------------

    private void generateFirstRow() {

        int nodesPlaced = 0;
        int numberOfNodes = random.nextInt(3, 6);

        while(nodesPlaced < numberOfNodes) {
            int col = random.nextInt(8);

            if(grid[0][col] == null) {
                Node node = new Node(nodeID, 0, col, NodeType.ENEMY);
            
                grid[0][col] = node;
                nodes[nodeID] = node;

                nodeID++;
                nodesPlaced++;
            }
        }

    }

    private void generateNextRow(int row) {

        for(int col = 0; col < cols; col++) {
            Node parent = grid[row-1][col];
            
            if(parent != null) {
                int[] possibleNodes = new int[5];
                int count = 0;
                
                // collect possible columns
                for(int offset = -2; offset <= 2; offset++) {
                    int nextCol = col + offset;
                    if(nextCol >= 0 && nextCol < cols) {
                        possibleNodes[count] = nextCol;
                        count++;
                    }
                }

                // create one reserved child
                Node child = null;
                while(child == null) {
                    int childCol = possibleNodes[random.nextInt(count)];
                    child = grid[row][childCol];
                    
                    if(child == null) {
                        NodeType type;
                        
                        if(row == rows-1) type = NodeType.REST;
                        else type = randomType();
                        
                        child = new Node(nodeID, row, childCol, type);
                        
                        grid[row][childCol] = child;
                        nodes[nodeID] = child;
                        nodeID++;
                    }

                    // try again, required
                    if(createsIntersection(parent, child)) {
                        if(child.getId() == nodeID - 1) {
                            grid[row][child.getCol()] = null;
                            nodes[child.getId()] = null;
                            nodeID--;
                        }

                        child = null;
                    }
                }
                parent.addEdge(child); 

                // chance extra child
                if(random.nextInt(100) < 25) {
                    int extraPosition = random.nextInt(count);
                    int extraCol = possibleNodes[extraPosition];

                    Node extraChild = grid[row][extraCol];
                    
                    if(extraChild == null) {
                        NodeType type;

                        if(row == rows-1) type = NodeType.REST;
                        else type = randomType();

                        extraChild = new Node(nodeID, row, extraCol, type);

                        grid[row][extraCol] = extraChild;
                        nodes[nodeID] = extraChild;
                        nodeID++;

                        if(!createsIntersection(parent, extraChild)) parent.addEdge(extraChild);
                        else {
                            grid[row][extraCol] = null;
                            nodes[extraChild.getId()] = null;
                            nodeID--;

                        }
                    }
                    else if(!createsIntersection(parent, extraChild)) parent.addEdge(extraChild);

                }
            }
        
            
        }

    }

    private NodeType randomType() {
        
        int chance = random.nextInt(100);

        if(chance < 40) return NodeType.ENEMY;
        else if(chance < 65) return NodeType.MYSTERY;
        else if(chance < 80) return NodeType.TREASURE;
        else if(chance < 95) return NodeType.REST;
        else return NodeType.MERCHANT;

    }

    private boolean createsIntersection(Node parent, Node child) {

        int row = parent.getRow();

        // check all nodes in the same parent row
        for(int col = 0; col < cols; col++) {
            Node otherParent = grid[row][col];

            if(otherParent == null || otherParent == parent) continue;

            ListNode edge = otherParent.getNeighbors().getHead();

            while(edge != null) {
                Node otherChild = edge.getData();

                // same destination row
                if(otherChild.getRow() == child.getRow()) {
                    if(parent.getCol() < otherParent.getCol() && child.getCol() > otherChild.getCol()) return true;

                    if(parent.getCol() > otherParent.getCol() && child.getCol() < otherChild.getCol()) return true;
                }

                edge = edge.getNext();
            }
        }

        return false;
    }

    // --------------------

    private void fixConsecutive() {

        for(int row = 1; row < rows-1; row++) {
            for(int col = 0; col < cols - 1; col++) {
                Node current = grid[row][col];
                Node next = grid[row][col + 1];
                
                if(current != null && next != null && current.getType() == next.getType()) {
                    if(current.getType() == NodeType.REST || current.getType() == NodeType.TREASURE || current.getType() == NodeType.MERCHANT) {
                        if(row == rows-1) continue;
                        
                        next.setType(randomNonSpecialDuplicate(current.getType()));
                    }
                }
            }
        }

    }


    // ensures that rerolls will get a unique node
    private NodeType randomNonSpecialDuplicate(NodeType oldType) {

        NodeType type;

        do type = randomType();
        while(type == oldType && (type == NodeType.REST || type == NodeType.TREASURE || type == NodeType.MERCHANT));

        return type;

    }

    // --------------------

    public void printMap() {

        System.out.println("\nMAP\n");

        for(int row = 0; row < rows; row++) {
            System.out.print("|");

            for(int col = 0; col < cols; col++) {
                if(grid[row][col] == null) System.out.print("      |");
                else System.out.print(String.format(" %02d", grid[row][col].getId()) + " " + getSymbol(grid[row][col].getType()) + " |");
            }

            System.out.println();
        }
        
    }

    public void printAdjList() {

        System.out.println("\nADJACENCY LIST\n");
        for(Node node : nodes) {
            if(node != null) {
                System.out.print(node.getId() + "" + getSymbol(node.getType()) + ": ");

                ListNode current = node.getNeighbors().getHead();

                while(current != null) {
                    System.out.print(current.getData().getId() + "" + getSymbol(current.getData().getType()) + " ");
                    current = current.getNext();
                }
                System.out.println();
            }
        }

    }

    public void printAdjMatrix() {

        System.out.print("\nADJACENCY MATRIX\n|    ");
        for(int i = 0; i < nodeID; i++) System.out.print("| " + String.format("%02d", i) + " ");
        System.out.println("|");

        for(int i = 0; i < nodeID; i++) {
            System.out.print("| " + String.format("%02d", i) + " ");

            for(int j = 0; j < nodeID; j++) System.out.print("| " + ((hasEdge(nodes[i], nodes[j])) ? "##" : "  ") + " ");
            System.out.println("|");
        }

    }

    private boolean hasEdge(Node parent, Node child) {
        
        ListNode current = parent.getNeighbors().getHead();

        while(current != null) {
            if(current.getData() == child) return true;
            current = current.getNext();
        }

        return false;

    }

    private char getSymbol(NodeType type) {

        return switch(type) {
            case ENEMY -> 'E';
            case MYSTERY -> '?';
            case TREASURE -> 'T';
            case REST -> 'R';
            case MERCHANT -> 'M';
            default -> ' ';
        };

    }

}