package com.akash.scheduler;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.RejectedExecutionException;

public class TaskScheduler implements AutoCloseable {

    private final PriorityBlockingQueue<Task> taskQueue =
            new PriorityBlockingQueue<>();

    private final Semaphore queueSlots;
    private final List<Thread> workers = new ArrayList<>();

    private volatile boolean accepting = true;

    public TaskScheduler(int workerCount, int queueCapacity) {

        if (workerCount <= 0 || queueCapacity <= 0) {
            throw new IllegalArgumentException(
                    "Worker count and queue capacity must be positive"
            );
        }

        queueSlots = new Semaphore(queueCapacity);

        for (int i = 1; i <= workerCount; i++) {
            Thread worker = new Thread(
                    this::workerLoop,
                    "scheduler-worker-" + i
            );

            workers.add(worker);
            worker.start();
        }
    }

    public synchronized void submit(Task task) {

        if (!accepting) {
            throw new RejectedExecutionException(
                    "Scheduler is shutting down"
            );
        }

        if (!queueSlots.tryAcquire()) {
            throw new RejectedExecutionException(
                    "Task queue is full"
            );
        }

        if (!task.claimForSubmission()) {
            queueSlots.release();
            throw new RejectedExecutionException(
                    "Task has already been submitted or executed"
            );
        }

        taskQueue.offer(task);
        System.out.println("Submitted: " + task.getId());
    }

    private void workerLoop() {

        while (accepting || !taskQueue.isEmpty()) {
            try {
                Task task = taskQueue.poll(
                        200, TimeUnit.MILLISECONDS
                );

                if (task == null) {
                    continue;
                }

                queueSlots.release();

                System.out.println(
                        Thread.currentThread().getName()
                        + " executing " + task.getId()
                );

                task.execute();

                System.out.println(
                        "Finished: " + task.getId()
                        + " | Status: " + task.getStatus()
                );

            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public synchronized void shutdown() {
        accepting = false;
    }

    public void awaitTermination() throws InterruptedException {
        for (Thread worker : workers) {
            worker.join();
        }
    }

    @Override
    public void close() throws InterruptedException {
        shutdown();
        awaitTermination();
    }
}
