package ds;

public class ArrayQueue<T> {
    private Object[] arr;
    private int head, tail, size;

    public ArrayQueue(int cap) { arr = new Object[Math.max(8, cap)]; }

    public void enqueue(T item) {
        if (size == arr.length) grow();
        arr[tail] = item;
        tail = (tail + 1) % arr.length;
        size++;
    }

    @SuppressWarnings("unchecked")
    public T dequeue() {
        if (size == 0) return null;
        T v = (T) arr[head];
        arr[head] = null;
        head = (head + 1) % arr.length;
        size--;
        return v;
    }

    public boolean isEmpty() { return size == 0; }

    private void grow() {
        Object[] next = new Object[arr.length * 2];
        for (int i = 0; i < size; i++) next[i] = arr[(head + i) % arr.length];
        arr = next;
        head = 0;
        tail = size;
    }
}
