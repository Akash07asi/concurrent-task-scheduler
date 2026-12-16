package com.akash.scheduler;

public class Main {

    public static void main(String[] args) throws InterruptedException {

        TaskScheduler scheduler = new TaskScheduler(3, 5);

        Task task1 = new Task("task-1", 1, 1, () -> {
            Thread.sleep(1000);
            return "Task 1 completed";
        });

        Task task2 = new Task("task-2", 3, 2, () -> {
            Thread.sleep(500);
            return "Task 2 completed";
        });

        Task task3 = new Task("task-3", 2, 1, () -> {
            Thread.sleep(700);
            return "Task 3 completed";
        });

        scheduler.submit(task1);
        scheduler.submit(task2);
        scheduler.submit(task3);

        scheduler.shutdown();
        scheduler.awaitTermination();

        System.out.println("\n--- Final Task Results ---");

        printTask(task1);
        printTask(task2);
        printTask(task3);
    }

    private static void printTask(Task task) {
        System.out.println(
                task.getId()
                + " | " + task.getStatus()
                + " | Attempts: " + task.getAttempts()
                + " | Result: " + task.getResult()
                + " | Error: " + task.getLastError()
        );
    }
}
