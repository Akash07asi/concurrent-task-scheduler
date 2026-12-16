package com.akash.scheduler;

import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

public class Task implements Comparable<Task> {

    private static final AtomicLong NEXT_SEQUENCE = new AtomicLong(0);

    private final String id;
    private final int priority;
    private final int maxRetries;
    private final Callable<String> action;
    private final long sequence;

    private final AtomicInteger attempts = new AtomicInteger(0);
    private final AtomicBoolean submitted = new AtomicBoolean(false);
    private final AtomicBoolean executionStarted = new AtomicBoolean(false);

    private volatile TaskStatus status = TaskStatus.SUBMITTED;
    private volatile String result;
    private volatile String lastError;

    public Task(String id, int priority, int maxRetries,
                Callable<String> action) {

        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Task ID cannot be empty");
        }
        if (maxRetries < 0) {
            throw new IllegalArgumentException("Retries cannot be negative");
        }
        if (action == null) {
            throw new IllegalArgumentException("Task action cannot be null");
        }

        this.id = id;
        this.priority = priority;
        this.maxRetries = maxRetries;
        this.action = action;
        this.sequence = NEXT_SEQUENCE.getAndIncrement();
    }

    boolean claimForSubmission() {
        return status == TaskStatus.SUBMITTED
                && submitted.compareAndSet(false, true);
    }

    public void execute() {
        if (!executionStarted.compareAndSet(false, true)) {
            throw new IllegalStateException("Task has already been executed");
        }

        status = TaskStatus.RUNNING;

        while (attempts.get() <= maxRetries) {
            attempts.incrementAndGet();

            try {
                result = action.call();
                status = TaskStatus.COMPLETED;
                return;
            } catch (Exception exception) {
                lastError = exception.getMessage();
            }
        }

        status = TaskStatus.FAILED;
    }

    @Override
    public int compareTo(Task other) {
        int priorityOrder = Integer.compare(other.priority, this.priority);

        if (priorityOrder != 0) {
            return priorityOrder;
        }

        return Long.compare(this.sequence, other.sequence);
    }

    public String getId() {
        return id;
    }

    public int getAttempts() {
        return attempts.get();
    }

    public TaskStatus getStatus() {
        return status;
    }

    public String getResult() {
        return result;
    }

    public String getLastError() {
        return lastError;
    }
}
