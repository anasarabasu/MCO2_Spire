package Tools;


public class ListNode {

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
