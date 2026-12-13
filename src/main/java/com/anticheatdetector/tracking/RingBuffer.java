package com.anticheatdetector.tracking;

/** Buffer circular de tamanho fixo. get(0) é o elemento mais recente. */
public final class RingBuffer<T> {
    private final Object[] data;
    private int head, size;

    public RingBuffer(int capacity) { data = new Object[capacity]; }

    public void add(T value) {
        data[head] = value;
        head = (head + 1) % data.length;
        if (size < data.length) size++;
    }

    @SuppressWarnings("unchecked")
    public T get(int age) {
        if (age < 0 || age >= size) return null;
        return (T) data[(head - 1 - age + data.length * 2) % data.length];
    }

    public int size() { return size; }

    public void clear() {
        java.util.Arrays.fill(data, null);
        head = size = 0;
    }
}
