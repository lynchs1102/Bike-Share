package ds;

public class CustomHashTable<K, V> {
    private static class Entry<K, V> {
        final K key;
        V val;
        Entry<K, V> next;
        Entry(K key, V val, Entry<K, V> next) { this.key = key; this.val = val; this.next = next; }
    }

    private Entry<K, V>[] table;
    private int size;

    @SuppressWarnings("unchecked")
    public CustomHashTable(int initialCap) { table = new Entry[Math.max(16, initialCap)]; }

    private int idx(K key, int len) { return (key == null ? 0 : (key.hashCode() & 0x7fffffff)) % len; }

    public void put(K key, V val) {
        if ((double) (size + 1) / table.length > 0.75) rehash();
        int i = idx(key, table.length);
        for (Entry<K, V> e = table[i]; e != null; e = e.next) {
            if (e.key.equals(key)) { e.val = val; return; }
        }
        table[i] = new Entry<>(key, val, table[i]);
        size++;
    }

    public V get(K key) {
        int i = idx(key, table.length);
        for (Entry<K, V> e = table[i]; e != null; e = e.next) {
            if (e.key.equals(key)) return e.val;
        }
        return null;
    }

    public int size() { return size; }

    public Object[] values() {
        Object[] out = new Object[size];
        int p = 0;
        for (Entry<K, V> head : table) {
            for (Entry<K, V> e = head; e != null; e = e.next) out[p++] = e.val;
        }
        return out;
    }

    @SuppressWarnings("unchecked")
    private void rehash() {
        Entry<K, V>[] old = table;
        table = new Entry[old.length * 2];
        for (Entry<K, V> head : old) {
            while (head != null) {
                Entry<K, V> next = head.next;
                int i = idx(head.key, table.length);
                head.next = table[i];
                table[i] = head;
                head = next;
            }
        }
    }
}
