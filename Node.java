import java.util.ArrayList;


enum NodeType {

    ENEMY,
    MYSTERY,
    TREASURE,
    REST,
    MERCHANT

}

public class Node {

    int id;
    int row;
    int col;
    NodeType type;

    ArrayList<Node> neighbors = new ArrayList<>();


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