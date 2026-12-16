package com.akash.scheduler;

import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class TaskSchedulerTest {

    @Test
    void workersShouldExecuteTasksConcurrently() throws InterruptedException {
        TaskScheduler scheduler = new TaskScheduler(2, 2);

        CountDownLatch started = new CountDownLatch(2);
        CountDownLatch release = new CountDownLatch(1);

        try {
            Task task1 = new Task("task-1", 1, 0, () -> {
                started.countDown();
                release.await();
                return "Done 1";
            });

            Task task2 = new Task("task-2", 1, 0, () -> {
                started.countDown();
                release.await();
                return "Done 2";
            });

            scheduler.submit(task1);
            scheduler.submit(task2);

            assertTrue(started.await(2, TimeUnit.SECONDS),
                    "Both workers should execute simultaneously");

            release.countDown();
            scheduler.shutdown();
            scheduler.awaitTermination();

            assertEquals(TaskStatus.COMPLETED, task1.getStatus());
            assertEquals(TaskStatus.COMPLETED, task2.getStatus());

        } finally {
            release.countDown();
            scheduler.shutdown();
            scheduler.awaitTermination();
        }
    }

    @Test
    void schedulerShouldRejectTasksWhenQueueIsFull()
            throws InterruptedException {

        TaskScheduler scheduler = new TaskScheduler(1, 1);

        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);

        try {
            Task running = new Task("running", 1, 0, () -> {
                started.countDown();
                release.await();
                return "Completed";
            });

            scheduler.submit(running);

            assertTrue(started.await(2, TimeUnit.SECONDS));

            Task queued = new Task("queued", 1, 0, () -> "Queued");

            scheduler.submit(queued);

            Task rejected = new Task("rejected", 1, 0,
                    () -> "Should not execute");

            assertThrows(
                    RejectedExecutionException.class,
                    () -> scheduler.submit(rejected)
            );

            release.countDown();
            scheduler.shutdown();
            scheduler.awaitTermination();

            assertEquals(TaskStatus.COMPLETED, running.getStatus());
            assertEquals(TaskStatus.COMPLETED, queued.getStatus());
            assertEquals(TaskStatus.SUBMITTED, rejected.getStatus());

        } finally {
            release.countDown();
            scheduler.shutdown();
            scheduler.awaitTermination();
        }
    }

    @Test
    void shutdownShouldAllowSubmittedTasksToComplete()
            throws InterruptedException {

        TaskScheduler scheduler = new TaskScheduler(2, 5);

        AtomicInteger completed = new AtomicInteger(0);

        Task task1 = new Task("one", 1, 0, () -> {
            completed.incrementAndGet();
            return "Done";
        });

        Task task2 = new Task("two", 1, 0, () -> {
            completed.incrementAndGet();
            return "Done";
        });

        scheduler.submit(task1);
        scheduler.submit(task2);

        scheduler.shutdown();
        scheduler.awaitTermination();

        assertEquals(2, completed.get());
        assertEquals(TaskStatus.COMPLETED, task1.getStatus());
        assertEquals(TaskStatus.COMPLETED, task2.getStatus());
    }
}
