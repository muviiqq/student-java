package edu.course.lab08;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BatchProcessorTest {

    private final BatchProcessor<Integer, Integer> processor = new BatchProcessor<>();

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
}