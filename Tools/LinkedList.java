package Tools;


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
