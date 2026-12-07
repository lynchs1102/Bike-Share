package ds;

public class SinglyLinkedList<T> {
    public static class Node<T> {
        public T data;
        public Node<T> next;
        public Node(T data) { this.data = data; }
    }

    private Node<T> head;
    private Node<T> tail;
    private int size;

    public void addFirst(T item) {
        Node<T> n = new Node<>(item);
        n.next = head;
        head = n;
        if (tail == null) tail = n;
        size++;
    }

    public void addLast(T item) {
        Node<T> n = new Node<>(item);
        if (tail == null) {
            head = tail = n;
        } else {
            tail.next = n;
            tail = n;
        }
        size++;
    }

    public Node<T> getHead() { return head; }
    public int size() { return size; }
}