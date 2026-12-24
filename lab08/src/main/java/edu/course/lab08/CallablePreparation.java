package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;


public final class CallablePreparation {

    private CallablePreparation() {
    }

  
    public static List<Integer> collectThree() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Callable<Integer> first = () -> 10;
            Callable<Integer> second = () -> 20;
            Callable<Integer> third = () -> 30;

            List<Future<Integer>> futures = new ArrayList<>(3);
            futures.add(executor.submit(first));
            futures.add(executor.submit(second));
            futures.add(executor.submit(third));

            List<Integer> results = new ArrayList<>(3);
            for (Future<Integer> future : futures) {
                try {
                    results.add(future.get());
                } catch (ExecutionException e) {
                    throw new IllegalStateException("Task failed unexpectedly", e.getCause());
                }
            }
            return results;
        } finally {
            executor.shutdown();
        }
    }
}