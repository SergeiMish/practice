package org.example;

public class BlockingQueue <T> {

    private final T[] buffer;
    private int head = 0;
    private int tail = 0;
    private int count = 0;
    private final int capacity;


    public BlockingQueue(int capacity) {
        T[] buffer = (T[]) new Object[capacity];
        this.buffer = buffer;
        this.capacity = capacity;
    }

    public synchronized void enqueue(T item) throws InterruptedException {
        while (count == capacity) {
            wait();
        }
        buffer[tail] = item;
        tail = (tail + 1) % capacity;
        count++;

        notifyAll();
    }

    public synchronized T dequeue() throws InterruptedException {
        while (count == 0) {
            wait();
        }
        T item = buffer[head];
        head = (head + 1) % capacity;
        count--;
        notifyAll();

        return item;
    }

    public synchronized int size() {
        return count;
    }
}
