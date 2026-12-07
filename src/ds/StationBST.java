package ds;

import Model.Station;

public class StationBST {
    public static class Node {
        public Station station;
        public Node left, right;
        public Node(Station station) { this.station = station; }
    }

    private Node root;

    public void insert(Station s) { root = insertRec(root, s); }

    private Node insertRec(Node n, Station s) {
        if (n == null) return new Node(s);
        int cmp = Integer.compare(s.totalTrips(), n.station.totalTrips());
        if (cmp == 0) cmp = s.getSI().compareTo(n.station.getSI());
        if (cmp < 0) n.left = insertRec(n.left, s);
        else if (cmp > 0) n.right = insertRec(n.right, s);
        else n.station = s;
        return n;
    }

    public Node getRoot() { return root; }
}