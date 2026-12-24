package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;


public class BatchProcessor<T, R> {

    public List<TaskResult<R>> processSequentially(List<T> inputs, TaskFunction<T, R> function) {
        if (inputs == null) {
            throw new IllegalArgumentException("inputs must not be null");
        }
        if (function == null) {
            throw new IllegalArgumentException("function must not be null");
        }
        List<TaskResult<R>> results = new ArrayList<>(inputs.size());
        for (int i = 0; i < inputs.size(); i++) {
            T input = inputs.get(i);
            try {
                R value = function.apply(input);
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
        if (inputs == null) {
            throw new IllegalArgumentException("inputs must not be null");
        }
        if (function == null) {
            throw new IllegalArgumentException("function must not be null");
        }
        if (executor == null) {
            throw new IllegalArgumentException("executor must not be null");
        }

        List<Future<R>> futures = new ArrayList<>(inputs.size());
        for (T input : inputs) {
            Callable<R> task = () -> function.apply(input);
            futures.add(executor.submit(task));
        }

        List<TaskResult<R>> results = new ArrayList<>(futures.size());
        try {
            for (int i = 0; i < futures.size(); i++) {
                try {
                    R value = futures.get(i).get();
                    results.add(TaskResult.success(i, value));
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    Exception exception = cause instanceof Exception
                            ? (Exception) cause
                            : new RuntimeException(cause);
                    results.add(TaskResult.failure(i, exception));
                }
            }
        } catch (InterruptedException e) {
            for (Future<R> future : futures) {
                future.cancel(true);
            }
            Thread.currentThread().interrupt();
            throw e;
        }
        return results;
    }
}