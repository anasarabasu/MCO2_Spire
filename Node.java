import java.util.ArrayList;


enum NodeType {

    ENEMY,
    MYSTERY,
    TREASURE,
    REST,
    MERCHANT

}

public class Node {

    private int id;
    private int row;
    private int col;
    private NodeType type;

    public NodeType getType() {return type;}


    private LinkedList neighbors = new LinkedList();


    public Node(int id, int row, int col, NodeType type) {
        this.id = id;
        this.row = row;
        this.col = col;
        this.type = type;
    }


    public void addEdge(Node node) {neighbors.add(node);}


    @Override
    public String toString() {return id + " (" + type + ") [" + row + "," + col + "]";}

}