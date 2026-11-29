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


    public void generateMap() {

        for(int row = 0; row < rows; row++) {
            
            int numberOfNodes;

            // The first and last row must only have 3-5 nodes
            if(row == 0 || row == 11) numberOfNodes = random.nextInt(3, 6);

            // Each other row may have at least one up to any number of nodes
            else numberOfNodes = random.nextInt(1, 9);

            generateRows(row, numberOfNodes);

        }

    }

    private void generateRows(int row, int numberOfNodes) {

        int nodesPlaced = 0;

        while(nodesPlaced < numberOfNodes) {

            int col = random.nextInt(8);

            if(grid[row][col] == null) {
                NodeType type;

                switch(row) {
                    case 0 -> type = NodeType.ENEMY;
                    case 11 -> type = NodeType.REST;
                    default -> type = randomType();
                }

                Node node = new Node(nodesPlaced, row, col, type);

                grid[row][col] = node;
                nodes[nodeID] = node;
                nodeID++;
                nodesPlaced++;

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


    public void printMap() {

        for(int row = 0; row < 12; row++) {
            for(int col = 0; col < 8; col++) {
                if(grid[row][col] == null) System.out.print("[ ] ");
                else System.out.print("[" + getSymbol(grid[row][col].getType()) + "] ");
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