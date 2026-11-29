import java.util.Random;

class MapGen {

    private int cols = 8;
    private int rows = 12;

    private Node[][] grid;
    private Node[] nodes;

    private int nodeID = 0;
    private Random random;


    public MapGen() {

        grid = new Node[rows][cols];
        nodes = new Node[rows*cols];
        random = new Random();

    }
    
    // --------------------

    public void generateMap() {

        generateFirstRow();
        for(int row = 1; row < rows; row++) generateNextRow(row);
        fixConsecutive();

        // generateEdges();
        printMap();
        printEdges();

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

    // private void generateEdges() {

    //     for(int row = 0; row < rows-1; row++) {
    //         for(int col = 0; col < cols; col++) {
    //             Node current = grid[row][col];

    //             if(current != null) connectNode(current);
    //         }
    //     }

    // }

    // private void connectNode(Node current) {

    //     // int row = current.getRow();
    //     // int col = current.getCol();

    //     // // search by distance: 0, +-1, +-2
    //     // for(int offset = 0; offset <= 2; offset++) {

    //     //     int left = col - offset;
    //     //     int right = col + offset;

    //     //     if(tryConnect(current, row + 1, left)) break;
    //     //     if(right != left && tryConnect(current, row + 1, right)) break;

    //     // }
    //     Node[] possibleNodes = new Node[5];
    //     int count = 0;

    //     int row = current.getRow();
    //     int col = current.getCol();

    //     for(int offset = -2; offset <= 2; offset++) {
    //         int nextCol = col + offset;

    //         if(nextCol >= 0 && nextCol < 8) {
    //             Node target = grid[row+1][nextCol];

    //             if(target != null) {
    //                 possibleNodes[count] = target;
    //                 count++;
    //             }
    //         }
    //     }

    //     if(count == 0) return;

    //     // ensures theres always one connections and doesnt terminate
    //     int first = random.nextInt(count);
    //     current.addEdge(possibleNodes[first]);
    //     possibleNodes[first] = null;

    //     // random connections
    //     int remaining = count - 1;
    //     int connections = random.nextInt(0, 2);
        
    //     if(connections > remaining) connections = remaining;

    //     while(connections > 0) {
    //         int index = random.nextInt(count);
            
    //         if(possibleNodes[index] != null) {
    //             current.addEdge(possibleNodes[index]);
    //             possibleNodes[index] = null;
    //             connections--;

    //         }
    //     }
        
    // }


    // private boolean tryConnect(Node current, int row, int col) {

    //     if(col < 0 || col >= cols) return false;

    //     Node target = grid[row][col];

    //     if(target == null) return false;
    //     if(createsIntersection(current, target)) return false;

    //     current.addEdge(target);

    //     return true;

    // }


    // // private boolean createsIntersection(Node current, Node target) {

    // //     int sourceCol = current.getCol();
    // //     int targetCol = target.getCol();

    // //     for(int col = 0; col < cols; col++) {
    // //         Node other = grid[current.getRow()][col];

    // //         if(other == null || other == current) continue;

    // //         ListNode neighbor = other.getNeighbors().getHead();

    // //         while(neighbor != null) {
    // //             Node otherTarget = neighbor.data;

    // //             int otherSourceCol = other.getCol();
    // //             int otherTargetCol = otherTarget.getCol();

    // //             // current is on the left
    // //             if(sourceCol < otherSourceCol) 
    // //                 if(targetCol > otherTargetCol) return true;

    // //             // current is on the right
    // //             else if(sourceCol > otherSourceCol) 
    // //                 if(targetCol < otherTargetCol) return true;

    // //             neighbor = neighbor.next;
    // //         }
    // //     }

    // //     return false;

    // // }

    // // --------------------


    // --------------------

    public void printEdges() {

        for(Node node : nodes) {
            if(node != null) {
                System.out.print(node.getId() + " -> ");

                ListNode current = node.getNeighbors().getHead();

                while(current != null) {
                    System.out.print(current.getData().getId() + " ");
                    current = current.getNext();

                }
                System.out.println();
            }
        }
    }


    public void printMap() {

        for(int row = 0; row < rows; row++) {
            System.out.print("|");

            for(int col = 0; col < cols; col++) {
                if(grid[row][col] == null) System.out.print("     |");
                else System.out.print(String.format("%02d", grid[row][col].getId()) + " " + getSymbol(grid[row][col].getType()) + " |");
            }

            System.out.println();
        }
        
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