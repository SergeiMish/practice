package org.example;

import java.util.concurrent.RecursiveTask;

  public class FactorialTask extends RecursiveTask<Long> {
    private final long low;
    private final long high;
    private static final int THRESHOLD = 5;

    public FactorialTask(long low, long high) {
        this.low = low;
        this.high = high;
    }

    @Override
    protected Long compute() {
        if (high - low < THRESHOLD) {
            return computeSequentially();
        }

        long mid = (low + high) / 2;
        FactorialTask left = new FactorialTask(low, mid);
        FactorialTask right = new FactorialTask(mid + 1, high);

        left.fork();
        long rightResult = right.compute();
        long leftResult = left.join();

        return leftResult * rightResult;
    }

    private Long computeSequentially() {
        long result = 1;
        for (long i = low; i <= high; i++) {
            result *= i;
        }
        return result;
    }
}