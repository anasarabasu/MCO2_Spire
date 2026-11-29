class ListNode {

    public Node data;
    public ListNode next;

    public ListNode(Node data) {
        this.data = data;
        this.next = null;
    }
    
}


public class LinkedList {

    private ListNode head;
    private ListNode tail;

    public void add(Node node) {

        ListNode newNode = new ListNode(node);

        if(head == null) {
            head = newNode;
            tail = newNode;   
        }
        else {
            tail.next = newNode;
            tail = newNode;
        }

    }

    public ListNode getHead() {return head;}

    public boolean isEmpty() {return head == null;}

}
