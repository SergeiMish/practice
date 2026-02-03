package org.example;

import java.util.Stack;

public class CustomStringBuilder {
    private char[] value;
    private int count;
    private static final int DEFAULT_CAPACITY = 16;
    private final Stack<Snapshot> history = new Stack<>();

    public CustomStringBuilder() {
        this.count = 0;
        this.value = new char[DEFAULT_CAPACITY];
    }

    public CustomStringBuilder append(String str) {
        history.push(createSnapshot());
        int len = str.length();
        capacity(count + len);
    str.getChars(0, len, value, count);
    count += len;
    return this;
}

    public void capacity(int capacity) {
        if (capacity > value.length) {
            char[] newValue = new char[capacity];
            System.arraycopy(value, 0, newValue, 0, count);
            value = newValue;
        }
    }

    private static class Snapshot {
        private final int count;
        private final char[] value;

        public Snapshot(int count, char[] value) {
            this.count = count;
            this.value = value;
        }
    }
    private Snapshot createSnapshot() {
        return new Snapshot(count, value.clone());
    }

    public void undo() {
        if (!history.isEmpty()) {
            Snapshot snapshot = history.pop();
            count = snapshot.count;
            value = snapshot.value;
        }
    }

    @Override
    public String toString() {
        return new String(value, 0, count);
    }
}
