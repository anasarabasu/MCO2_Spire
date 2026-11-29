class ListNode {

    private Node data;
    public Node getData() {return data;}

    private ListNode next;
    public void setNext(ListNode next) {this.next = next;}

    public ListNode getNext() {return next;}

    public ListNode(Node data) {
        this.data = data;
        this.next = null;
    }
    
}


public class LinkedList {

    private ListNode head;
    public ListNode getHead() {return head;}
    
    private ListNode tail;

    public void add(Node node) {

        ListNode newNode = new ListNode(node);

        if(head == null) {
            head = newNode;
            tail = newNode;   
        }
        else {
            tail.setNext(newNode);
            tail = newNode;
        }

    }


    public boolean isEmpty() {return head == null;}

}
