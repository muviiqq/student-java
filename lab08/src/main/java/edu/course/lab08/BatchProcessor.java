package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;

public final class BatchProcessor<T, R> {

    public List<TaskResult<R>> processSequentially(
            List<T> inputs,
            TaskFunction<T, R> function) {
        if (inputs == null) {
            throw new IllegalArgumentException("inputs must not be null");
        }
        if (function == null) {
            throw new IllegalArgumentException("function must not be null");
        }

        List<TaskResult<R>> results = new ArrayList<>(inputs.size());
        for (int i = 0; i < inputs.size(); i++) {
            try {
                R value = function.apply(inputs.get(i));
                results.add(TaskResult.success(i, value));
            } catch (Exception e) {
                results.add(TaskResult.failure(i, e));
            }
        }
        return results;
    }

    public List<TaskResult<R>> processConcurrently(
            List<T> inputs,
            TaskFunction<T, R> function,
            ExecutorService executor) throws InterruptedException {
        throw new UnsupportedOperationException("Implement in lab08");
    }
}