package algo;

import Model.Station;
import ds.ArrayQueue;
import ds.ArrayStack;
import ds.SinglyLinkedList;
import ds.StationGraph;

public class GraphEngine {

    public static class PathResult {
        public final double totalKm;
        public final Station[] stations;
        public PathResult(double totalKm, Station[] stations) {
            this.totalKm = totalKm;
            this.stations = stations;
        }
    }

    public static class RouteInfo {
        public final Station from;
        public final Station to;
        public final int frequency;
        public final double distanceKm;
        public RouteInfo(Station from, Station to, int frequency, double distanceKm) {
            this.from = from; this.to = to; this.frequency = frequency; this.distanceKm = distanceKm;
        }
    }

    public static PathResult shortestPath(StationGraph g, int src, int dst) {
        int n = g.getVertexCount();
        double[] dist = new double[n];
        int[] prev = new int[n];
        boolean[] vis = new boolean[n];
        for (int i = 0; i < n; i++) { dist[i] = Double.POSITIVE_INFINITY; prev[i] = -1; }
        dist[src] = 0.0;

        int[] hv = new int[n * 4 + 16];
        double[] hd = new double[n * 4 + 16];
        int hSize = 0;
        hv[hSize] = src; hd[hSize] = 0.0; hSize++;

        while (hSize > 0) {
            int u = hv[0];
            double d = hd[0];
            hv[0] = hv[--hSize];
            hd[0] = hd[hSize];
            siftDown(hv, hd, hSize, 0);

            if (vis[u]) continue;
            vis[u] = true;
            if (u == dst) break;

            for (SinglyLinkedList.Node<StationGraph.RouteEdge> cur = g.getEdges(u).getHead();
                 cur != null; cur = cur.next) {
                int v = cur.data.toIndex;
                double nd = d + cur.data.distanceKm;
                if (!vis[v] && nd < dist[v]) {
                    dist[v] = nd;
                    prev[v] = u;
                    hv[hSize] = v; hd[hSize] = nd;
                    siftUp(hv, hd, hSize++);
                }
            }
        }

        if (Double.isInfinite(dist[dst])) return new PathResult(Double.POSITIVE_INFINITY, new Station[0]);
        SinglyLinkedList<Station> rev = new SinglyLinkedList<>();
        for (int at = dst; at != -1; at = prev[at]) rev.addFirst(g.getStation(at));
        Station[] path = new Station[rev.size()];
        int k = 0;
        for (SinglyLinkedList.Node<Station> c = rev.getHead(); c != null; c = c.next) path[k++] = c.data;
        return new PathResult(dist[dst], path);
    }

    public static Station[] mostConnected(StationGraph g, int topK) {
        int n = g.getVertexCount();
        Station[] copy = new Station[n];
        for (int i = 0; i < n; i++) copy[i] = g.getStation(i);
        int limit = Math.min(topK, n);
        for (int i = 0; i < limit; i++) {
            int best = i;
            for (int j = i + 1; j < n; j++) {
                if (copy[j].getDegreeConnections() > copy[best].getDegreeConnections()) best = j;
            }
            Station tmp = copy[i]; copy[i] = copy[best]; copy[best] = tmp;
        }
        Station[] out = new Station[limit];
        System.arraycopy(copy, 0, out, 0, limit);
        return out;
    }

    public static RouteInfo[] topFrequentRoutes(StationGraph g, int topK) {
        SinglyLinkedList<RouteInfo> list = new SinglyLinkedList<>();
        for (int u = 0; u < g.getVertexCount(); u++) {
            for (SinglyLinkedList.Node<StationGraph.RouteEdge> cur = g.getEdges(u).getHead();
                 cur != null; cur = cur.next) {
                list.addLast(new RouteInfo(g.getStation(u), g.getStation(cur.data.toIndex),
                        cur.data.frequency, cur.data.distanceKm));
            }
        }
        RouteInfo[] arr = new RouteInfo[list.size()];
        int p = 0;
        for (SinglyLinkedList.Node<RouteInfo> c = list.getHead(); c != null; c = c.next) arr[p++] = c.data;
        int limit = Math.min(topK, arr.length);
        for (int i = 0; i < limit; i++) {
            int best = i;
            for (int j = i + 1; j < arr.length; j++) {
                if (arr[j].frequency > arr[best].frequency) best = j;
            }
            RouteInfo tmp = arr[i]; arr[i] = arr[best]; arr[best] = tmp;
        }
        RouteInfo[] out = new RouteInfo[limit];
        System.arraycopy(arr, 0, out, 0, limit);
        return out;
    }

    public static SinglyLinkedList<Integer> bfs(StationGraph g, int start) {
        boolean[] vis = new boolean[g.getVertexCount()];
        SinglyLinkedList<Integer> order = new SinglyLinkedList<>();
        ArrayQueue<Integer> q = new ArrayQueue<>(g.getVertexCount());
        vis[start] = true; q.enqueue(start);
        while (!q.isEmpty()) {
            int u = q.dequeue(); order.addLast(u);
            for (SinglyLinkedList.Node<StationGraph.RouteEdge> c = g.getEdges(u).getHead(); c != null; c = c.next) {
                if (!vis[c.data.toIndex]) { vis[c.data.toIndex] = true; q.enqueue(c.data.toIndex); }
            }
        }
        return order;
    }

    public static SinglyLinkedList<Integer> dfs(StationGraph g, int start) {
        boolean[] vis = new boolean[g.getVertexCount()];
        SinglyLinkedList<Integer> order = new SinglyLinkedList<>();
        ArrayStack<Integer> st = new ArrayStack<>(g.getVertexCount());
        st.push(start);
        while (!st.isEmpty()) {
            int u = st.pop();
            if (vis[u]) continue;
            vis[u] = true; order.addLast(u);
            for (SinglyLinkedList.Node<StationGraph.RouteEdge> c = g.getEdges(u).getHead(); c != null; c = c.next) {
                if (!vis[c.data.toIndex]) st.push(c.data.toIndex);
            }
        }
        return order;
    }

    private static void siftUp(int[] hv, double[] hd, int i) {
        while (i > 0) {
            int p = (i - 1) / 2;
            if (hd[i] >= hd[p]) break;
            swap(hv, hd, i, p); i = p;
        }
    }

    private static void siftDown(int[] hv, double[] hd, int n, int i) {
        while (true) {
            int l = 2 * i + 1, r = 2 * i + 2, best = i;
            if (l < n && hd[l] < hd[best]) best = l;
            if (r < n && hd[r] < hd[best]) best = r;
            if (best == i) break;
            swap(hv, hd, i, best); i = best;
        }
    }

    private static void swap(int[] hv, double[] hd, int i, int j) {
        int tv = hv[i]; hv[i] = hv[j]; hv[j] = tv;
        double td = hd[i]; hd[i] = hd[j]; hd[j] = td;
    }
}