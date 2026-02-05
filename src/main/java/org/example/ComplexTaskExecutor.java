package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ComplexTaskExecutor {

    private final int poolSize;


    public ComplexTaskExecutor(int poolSize) {
        this.poolSize = poolSize;
    }

    public void executeTasks(int NumberOfTasks) {

        ExecutorService executor = Executors.newFixedThreadPool(poolSize);

        List<ComplexTask> tasks = new ArrayList<>();

        CyclicBarrier barrier = new CyclicBarrier(NumberOfTasks, () -> {
            System.out.println("Все задачи выполнены");
            int totalResult = 0;
            for (ComplexTask task : tasks) {
                totalResult += task.getResult();
            }
            System.out.println("Сумма результатов всех задач: " + totalResult);
        });

        for (int i = 0; i < NumberOfTasks; i++) {
            ComplexTask task = new ComplexTask(i);
            tasks.add(task);

            executor.submit(() -> {
                task.execute();
                try {
                    barrier.await();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }
        executor.shutdown();
        try {
            if (!executor.awaitTermination(10, java.util.concurrent.TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

}

