package ds;

import Model.Station;

public class StationMaxHeap {
    private Station[] heap;
    private int size;

    public StationMaxHeap(int cap) { heap = new Station[Math.max(8, cap)]; }
    public boolean isEmpty() { return size == 0; }

    public void insert(Station s) {
        if (size == heap.length) grow();
        heap[size] = s;
        siftUp(size++);
    }

    public Station extractMax() {
        if (size == 0) return null;
        Station top = heap[0];
        heap[0] = heap[--size];
        heap[size] = null;
        if (size > 0) siftDown(0);
        return top;
    }

    private void siftUp(int i) {
        while (i > 0) {
            int p = (i - 1) / 2;
            if (heap[i].getPriorityScore() <= heap[p].getPriorityScore()) break;
            swap(i, p); i = p;
        }
    }

    private void siftDown(int i) {
        while (true) {
            int l = 2 * i + 1, r = 2 * i + 2, best = i;
            if (l < size && heap[l].getPriorityScore() > heap[best].getPriorityScore()) best = l;
            if (r < size && heap[r].getPriorityScore() > heap[best].getPriorityScore()) best = r;
            if (best == i) break;
            swap(i, best); i = best;
        }
    }

    private void swap(int i, int j) {
        Station t = heap[i]; heap[i] = heap[j]; heap[j] = t;
    }

    private void grow() {
        Station[] next = new Station[heap.length * 2];
        System.arraycopy(heap, 0, next, 0, size);
        heap = next;
    }
}