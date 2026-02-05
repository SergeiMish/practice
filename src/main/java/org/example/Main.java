package org.example;

public class Main {

    public static void main(String[] args) {
        BlockingQueue<Integer> queue = new BlockingQueue<>(2); // размер 2

        Thread producer = new Thread(() -> {
            try {
                for (int i = 1; i <= 5; i++) {
                    System.out.println("Производитель: кладу " + i);
                    queue.enqueue(i);
                    System.out.println("Производитель: положил " + i);
                    Thread.sleep(500);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        Thread consumer = new Thread(() -> {
            try {
                for (int i = 0; i < 5; i++) {
                    Integer item = queue.dequeue();
                    System.out.println("Потребитель: получил " + item);
                    Thread.sleep(800);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        producer.start();
        consumer.start();

        try {
            producer.join();
            consumer.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("Тест завершён.");
    }
}

