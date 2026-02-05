package org.example;

public class ComplexTask {
    private final int taskId;
    private int result;

    public ComplexTask(int taskId) {
        this.taskId = taskId;
    }

    public void run() {
        execute();
    }

    public void execute() {
        System.out.println("Task " + taskId + " is executing...");
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        result = taskId * taskId;
        System.out.println("Task " + taskId + " is completed");
    }

    public int getResult() {
        return result;
    }
}
