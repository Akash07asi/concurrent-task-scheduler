package com.akash.scheduler;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TaskTest {

    @Test
    void taskShouldCompleteSuccessfully() {
        Task task = new Task(
                "test-1", 1, 0,
                () -> "Success"
        );

        task.execute();

        assertEquals(TaskStatus.COMPLETED, task.getStatus());
        assertEquals("Success", task.getResult());
        assertEquals(1, task.getAttempts());
    }

    @Test
    void higherPriorityTaskShouldComeFirst() {
        Task low = new Task("low", 1, 0, () -> "Low");
        Task high = new Task("high", 3, 0, () -> "High");

        assertTrue(high.compareTo(low) < 0);
    }

    @Test
    void failedTaskShouldRetry() {
        int[] attempts = {0};

        Task task = new Task("retry", 1, 2, () -> {
            attempts[0]++;

            if (attempts[0] < 3) {
                throw new RuntimeException("Temporary failure");
            }

            return "Recovered";
        });

        task.execute();

        assertEquals(TaskStatus.COMPLETED, task.getStatus());
        assertEquals(3, task.getAttempts());
        assertEquals("Recovered", task.getResult());
    }

    @Test
    void taskShouldFailAfterMaximumRetries() {
        Task task = new Task(
                "failure", 1, 2,
                () -> {
                    throw new RuntimeException("Failed");
                }
        );

        task.execute();

        assertEquals(TaskStatus.FAILED, task.getStatus());
        assertEquals(3, task.getAttempts());
    }
}
