package ds;

public class ArrayStack<T> {
    private Object[] arr;
    private int top;

    public ArrayStack(int cap) { arr = new Object[Math.max(8, cap)]; }

    public void push(T item) {
        if (top == arr.length) grow();
        arr[top++] = item;
    }

    @SuppressWarnings("unchecked")
    public T pop() {
        if (top == 0) return null;
        T v = (T) arr[--top];
        arr[top] = null;
        return v;
    }

    public boolean isEmpty() { return top == 0; }

    private void grow() {
        Object[] next = new Object[arr.length * 2];
        System.arraycopy(arr, 0, next, 0, top);
        arr = next;
    }
}