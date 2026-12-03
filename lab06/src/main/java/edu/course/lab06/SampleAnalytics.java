package edu.course.lab06;

import java.util.*;

public class SampleAnalytics {

    public Map<SampleStatus, Integer> countByStatus(List<DataSample> samples) {
        Map<SampleStatus, Integer> counts = new HashMap<>();
        for (DataSample sample : samples) {
            counts.put(sample.getStatus(), counts.getOrDefault(sample.getStatus(), 0) + 1);
        }
        return counts;
    }

    public Set<String> uniqueSources(List<DataSample> samples) {
        Set<String> sources = new HashSet<>();
        for (DataSample sample : samples) {
            sources.add(sample.getSource());
        }
        return sources;
    }

    public List<DataSample> sortedSamples(List<DataSample> samples) {
        List<DataSample> sorted = new ArrayList<>(samples); // копируем в новый список
        
        sorted.sort(Comparator
                .comparingInt(DataSample::getFeatureCount)
                .thenComparing(DataSample::getId));
        
        return sorted;
    }
}