# Concurrent Task Scheduler

A Java-based concurrent task scheduling system that executes prioritized tasks using a configurable worker-thread pool.

The project explores Java concurrency, thread synchronization, priority queues, task lifecycle management, failure handling, and automated testing.

## Features

- **Concurrent Execution:** Multiple worker threads execute tasks simultaneously.
- **Priority Scheduling:** Higher-priority tasks are selected before lower-priority tasks waiting in the queue.
- **Bounded Queue:** Limits the number of waiting tasks and rejects submissions when capacity is exhausted.
- **Retry Mechanism:** Retries failed tasks up to a configurable maximum.
- **Task Lifecycle:** Tracks task states: SUBMITTED, RUNNING, COMPLETED, and FAILED.
- **Graceful Shutdown:** Stops accepting new tasks and allows queued tasks to finish.
- **Automated Testing:** JUnit 5 tests cover task behavior and scheduler functionality.

## Tech Stack

- Java 17+
- Maven
- JUnit 5
- Java Concurrency Utilities
- Git

## Architecture

```text
                  Client
                    |
                    v
              Task Scheduler
                    |
                    v
               Priority Queue
                    |
          +---------+---------+
          |         |         |
          v         v         v
       Worker 1  Worker 2  Worker 3
          |         |         |
          +---------+---------+
                    |
                    v
               Task Results
```

## Project Structure

```text
concurrent-task-scheduler/
|
├── pom.xml
├── README.md
|
└── src/
    ├── main/
    │   └── java/com/akash/scheduler/
    │       ├── Main.java
    │       ├── Task.java
    │       ├── TaskStatus.java
    │       └── TaskScheduler.java
    │
    └── test/
        └── java/com/akash/scheduler/
            ├── TaskTest.java
            └── TaskSchedulerTest.java
```

## Getting Started

### Prerequisites

- Java 17 or newer
- Maven

Check installations:

```bash
java -version
mvn -version
```

### Clone the repository

```bash
git clone <YOUR_REPOSITORY_URL>
cd concurrent-task-scheduler
```

### Build the project

```bash
mvn clean package
```

### Run the application

```bash
java -cp target/classes com.akash.scheduler.Main
```

### Run tests

```bash
mvn clean test
```

## How It Works

### 1. Task

Each task contains:

- Unique task ID
- Priority
- Maximum retry count
- Executable action
- Current execution status
- Execution attempts and result

Tasks are ordered by priority. Higher numerical priority values come first. Tasks with equal priority retain submission order.

### 2. Task Scheduler

The scheduler manages:

- A priority-based blocking queue.
- A configurable number of worker threads.
- Queue capacity using a semaphore.
- Task submission and rejection.
- Worker execution and shutdown.

### 3. Worker Threads

Workers retrieve waiting tasks and execute them independently.

Multiple workers can process different tasks simultaneously.

Priority determines which waiting task is selected next; it does not guarantee execution or completion order across multiple workers.

### 4. Retry Handling

If a task fails, the scheduler's task execution logic retries it until the configured retry limit is exhausted.

Total attempts = Maximum retries + 1.

### 5. Graceful Shutdown

The scheduler stops accepting new submissions and allows workers to finish queued tasks before termination.

## Testing

JUnit 5 tests currently cover:

| Test Area | What is verified |
|---|---|
| Task execution | Successful completion |
| Priority | Higher priority sorts first |
| Retry | Failed attempts are retried |
| Failure handling | Task fails after retry limit |
| Concurrency | Multiple workers execute simultaneously |
| Queue capacity | Excess submissions are rejected |
| Shutdown | Submitted tasks complete before termination |

Run all tests:

```bash
mvn clean test
```

## Core Concepts Demonstrated

- Object-Oriented Programming
- Java Multithreading
- Producer-Consumer Pattern
- Thread Synchronization
- Priority Queues
- Semaphore
- BlockingQueue
- Atomic Variables
- Exception Handling
- Unit and Concurrency Testing
- Maven Dependency Management

## Current Scope and Limitations

This is an educational project demonstrating fundamental concurrency concepts.

It currently does not provide:

- Persistent task storage.
- Distributed task execution.
- Task cancellation and rescheduling.
- Guaranteed execution ordering across multiple workers.
- Durable recovery after application crashes.
- Production-grade monitoring and metrics.

These are potential future improvements.


