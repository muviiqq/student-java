package edu.course.lab08;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class NumericBatchAnalysisTest {

    @Test
    void sumAndAverageOfValidPart() {
        NumericBatchAnalysis.SumAverage result = NumericBatchAnalysis.sumAndAverage(new int[]{1, 2, 3});
        assertEquals(6L, result.sum());
        assertEquals(2.0, result.average(), 1e-9);
    }

    @Test
    void sumAndAverageOfEmptyPartThrows() {
        assertThrows(IllegalArgumentException.class, () -> NumericBatchAnalysis.sumAndAverage(new int[]{}));
    }

    @Test
    void sumAndAverageOfNullPartThrows() {
        assertThrows(IllegalArgumentException.class, () -> NumericBatchAnalysis.sumAndAverage(null));
    }

    @Test
    void analyzeMultiplePartsConcurrently() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<int[]> parts = NumericBatchAnalysis.split(new int[]{1, 2, 3, 4, 5, 6}, 2);
            List<TaskResult<NumericBatchAnalysis.SumAverage>> results =
                    NumericBatchAnalysis.analyze(parts, executor);

            assertEquals(2, results.size());
            assertTrue(results.get(0).isSuccess());
            assertEquals(6L, results.get(0).value().sum());
            assertEquals(2.0, results.get(0).value().average(), 1e-9);
            assertTrue(results.get(1).isSuccess());
            assertEquals(15L, results.get(1).value().sum());
            assertEquals(5.0, results.get(1).value().average(), 1e-9);
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    @Test
    void analyzeInvalidPartReturnsFailure() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<int[]> parts = List.of(new int[]{1, 2}, new int[]{});
            List<TaskResult<NumericBatchAnalysis.SumAverage>> results =
                    NumericBatchAnalysis.analyze(parts, executor);

            assertTrue(results.get(0).isSuccess());
            assertFalse(results.get(1).isSuccess());
            assertNotNull(results.get(1).error());
        } finally {
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        }
    }
}