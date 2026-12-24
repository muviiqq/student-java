package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;


public final class NumericBatchAnalysis {

    public record SumAverage(long sum, double average) {
    }

    private NumericBatchAnalysis() {
    }


    public static SumAverage sumAndAverage(int[] part) {
        if (part == null) {
            throw new IllegalArgumentException("part must not be null");
        }
        if (part.length == 0) {
            throw new IllegalArgumentException("part must not be empty");
        }
        long sum = 0;
        for (int value : part) {
            sum += value;
        }
        return new SumAverage(sum, (double) sum / part.length);
    }

    /**
     * Разбивает массив на примерно равные части.
     */
    public static List<int[]> split(int[] data, int parts) {
        if (data == null) {
            throw new IllegalArgumentException("data must not be null");
        }
        if (parts <= 0) {
            throw new IllegalArgumentException("parts must be positive");
        }
        if (data.length == 0) {
            return List.of();
        }
        int chunk = (data.length + parts - 1) / parts;
        List<int[]> result = new ArrayList<>();
        for (int start = 0; start < data.length; start += chunk) {
            int end = Math.min(start + chunk, data.length);
            int[] slice = new int[end - start];
            System.arraycopy(data, start, slice, 0, slice.length);
            result.add(slice);
        }
        return result;
    }

    /**
     * Обрабатывает части конкурентно через BatchProcessor.
     */
    public static List<TaskResult<SumAverage>> analyze(
            List<int[]> parts,
            ExecutorService executor) throws InterruptedException {
        BatchProcessor<int[], SumAverage> processor = new BatchProcessor<>();
        return processor.processConcurrently(parts, NumericBatchAnalysis::sumAndAverage, executor);
    }
}