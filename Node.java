enum NodeType {

    ENEMY,
    MYSTERY,
    TREASURE,
    REST,
    MERCHANT

}

public class Node {

    private int id;
    public int getId() {return id;}

    private int row;
    public int getRow() {return row;}

    private int col;
    public int getCol() {return col;}

    private NodeType type;
    public NodeType getType() {return type;}
    public void setType(NodeType type) {this.type = type;}

    private LinkedList neighbors = new LinkedList();
    public LinkedList getNeighbors() {return neighbors;}


    public Node(int id, int row, int col, NodeType type) {
        this.id = id;
        this.row = row;
        this.col = col;
        this.type = type;
    }


    public void addEdge(Node node) {
        ListNode current = neighbors.getHead();
        
        while(current != null) {
            if(current.getData().getId() == node.getId()) return;
            current = current.getNext();
        }        
        neighbors.add(node);
    }

    
    @Override
    public String toString() {return id + " (" + type + ") [" + row + "," + col + "]";}



}