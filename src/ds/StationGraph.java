package ds;

import Model.Station;

public class StationGraph {
    public static class RouteEdge {
        public final int toIndex;
        public final double distanceKm;
        public int frequency;

        public RouteEdge(int toIndex, double distanceKm) {
            this.toIndex = toIndex;
            this.distanceKm = distanceKm;
            this.frequency = 1;
        }
    }

    private Station[] stations;
    private SinglyLinkedList<RouteEdge>[] adj;
    private final CustomHashTable<String, Integer> idToIndex;
    private int count;

    @SuppressWarnings("unchecked")
    public StationGraph(int cap) {
        int c = Math.max(32, cap);
        stations = new Station[c];
        adj = new SinglyLinkedList[c];
        idToIndex = new CustomHashTable<>(c * 2);
        for (int i = 0; i < c; i++) adj[i] = new SinglyLinkedList<>();
    }

    public int getOrAddStation(Station s) {
        Integer existing = idToIndex.get(s.getSI());
        if (existing != null) return existing;
        if (count == stations.length) grow();
        int idx = count++;
        stations[idx] = s;
        idToIndex.put(s.getSI(), idx);
        return idx;
    }

    public void recordRoute(String fromId, String toId, double distKm) {
        Integer u = idToIndex.get(fromId);
        Integer v = idToIndex.get(toId);
        if (u == null || v == null || u.equals(v)) return;
        for (SinglyLinkedList.Node<RouteEdge> cur = adj[u].getHead(); cur != null; cur = cur.next) {
            if (cur.data.toIndex == v) {
                cur.data.frequency++;
                return;
            }
        }
        adj[u].addLast(new RouteEdge(v, distKm));
        stations[u].incrementDegree();
        stations[v].incrementDegree();
    }

    @SuppressWarnings("unchecked")
    private void grow() {
        int nextCap = stations.length * 2;
        Station[] ns = new Station[nextCap];
        SinglyLinkedList<RouteEdge>[] na = new SinglyLinkedList[nextCap];
        System.arraycopy(stations, 0, ns, 0, count);
        System.arraycopy(adj, 0, na, 0, count);
        for (int i = count; i < nextCap; i++) na[i] = new SinglyLinkedList<>();
        stations = ns;
        adj = na;
    }

    public int getVertexCount() { return count; }
    public Station getStation(int i) { return stations[i]; }
    public Integer getIndex(String id) { return idToIndex.get(id); }
    public SinglyLinkedList<RouteEdge> getEdges(int i) { return adj[i]; }
}