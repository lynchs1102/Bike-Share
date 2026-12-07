package algo;

import Model.Station;
import ds.SinglyLinkedList;
import ds.StationBST;

public class TreeEngine {
    public static void inOrder(StationBST.Node n, SinglyLinkedList<Station> out) {
        if (n == null) return;
        inOrder(n.left, out);
        out.addLast(n.station);
        inOrder(n.right, out);
    }

    public static void preOrder(StationBST.Node n, SinglyLinkedList<Station> out) {
        if (n == null) return;
        out.addLast(n.station);
        preOrder(n.left, out);
        preOrder(n.right, out);
    }

    public static void postOrder(StationBST.Node n, SinglyLinkedList<Station> out) {
        if (n == null) return;
        postOrder(n.left, out);
        postOrder(n.right, out);
        out.addLast(n.station);
    }
}