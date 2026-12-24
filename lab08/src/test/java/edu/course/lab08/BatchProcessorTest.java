package edu.course.lab08;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class BatchProcessorTest {

    private final BatchProcessor<Integer, Integer> processor = new BatchProcessor<>();

    // ---- processSequentially ----

    @Test
    void sequentialEmptyInput() {
        assertTrue(processor.processSequentially(List.of(), x -> x * 2).isEmpty());
    }

    @Test
    void sequentialSeveralSuccesses() {
        List<TaskResult<Integer>> results = processor.processSequentially(List.of(1, 2, 3), x -> x * 2);
        assertEquals(3, results.size());
        for (int i = 0; i < 3; i++) {
            assertTrue(results.get(i).isSuccess());
            assertEquals(i, results.get(i).index());
            assertEquals((i + 1) * 2, results.get(i).value());
        }
    }

    @Test
    void sequentialOneFailureKeepsOthers() {
        List<TaskResult<Integer>> results = processor.processSequentially(
                List.of(1, 2, 3),
                x -> {
                    if (x == 2) throw new IllegalStateException("boom");
                    return x * 10;
                });
        assertTrue(results.get(0).isSuccess());
        assertFalse(results.get(1).isSuccess());
        assertEquals("boom", results.get(1).error().getMessage());
        assertTrue(results.get(2).isSuccess());
    }

    @Test
    void sequentialDoesNotModifyInput() {
        List<Integer> input = new ArrayList<>(List.of(1, 2, 3));
        List<Integer> copy = new ArrayList<>(input);
        processor.processSequentially(input, x -> x);
        assertEquals(copy, input);
    }

    // ---- processConcurrently ----

    @Test
    void concurrentEmptyInput() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            assertTrue(processor.processConcurrently(List.of(), x -> x * 2, executor).isEmpty());
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    @Test
    void concurrentSeveralSuccesses() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<Integer>> results = processor.processConcurrently(
                    List.of(1, 2, 3), x -> x * 2, executor);
            assertEquals(3, results.size());
            for (int i = 0; i < 3; i++) {
                assertTrue(results.get(i).isSuccess());
                assertEquals(i, results.get(i).index());
                assertEquals((i + 1) * 2, results.get(i).value());
            }
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    @Test
    void concurrentPreservesInputOrderEvenWhenCompletionOrderDiffers() throws Exception {
        CountDownLatch firstDone = new CountDownLatch(1);
        CountDownLatch secondDone = new CountDownLatch(1);

        BatchProcessor<String, String> stringProcessor = new BatchProcessor<>();
        ExecutorService executor = Executors.newFixedThreadPool(3);
        try {
            TaskFunction<String, String> function = input -> {
                switch (input) {
                    case "c":
                        firstDone.countDown();
                        return "C";
                    case "b":
                        firstDone.await();
                        secondDone.countDown();
                        return "B";
                    case "a":
                        secondDone.await();
                        return "A";
                    default:
                        return input;
                }
            };

            List<TaskResult<String>> results = stringProcessor.processConcurrently(
                    List.of("a", "b", "c"), function, executor);
            assertEquals("A", results.get(0).value());
            assertEquals("B", results.get(1).value());
            assertEquals("C", results.get(2).value());
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    @Test
    void concurrentOneFailureKeepsOthers() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<Integer>> results = processor.processConcurrently(
                    List.of(1, 2, 3),
                    x -> {
                        if (x == 2) throw new IllegalStateException("boom");
                        return x * 10;
                    },
                    executor);
            assertTrue(results.get(0).isSuccess());
            assertFalse(results.get(1).isSuccess());
            assertEquals("boom", results.get(1).error().getMessage());
            assertTrue(results.get(2).isSuccess());
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    @Test
    void concurrentDoesNotModifyInput() throws Exception {
        List<Integer> input = new ArrayList<>(List.of(1, 2, 3));
        List<Integer> copy = new ArrayList<>(input);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            processor.processConcurrently(input, x -> x, executor);
            assertEquals(copy, input);
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    @Test
    void concurrentDoesNotShutDownExecutor() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            processor.processConcurrently(List.of(1, 2, 3), x -> x * 2, executor);
            assertFalse(executor.isShutdown(), "BatchProcessor must not shut down the executor");
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }
}