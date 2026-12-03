package edu.course.lab06;

import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class SampleAnalyticsTest {

    private final SampleAnalytics analytics = new SampleAnalytics();
    private final List<DataSample> samples = List.of(
            new DataSample("S-2", "cam-1", 100, SampleStatus.READY),
            new DataSample("S-1", "cam-2", 200, SampleStatus.NEW),
            new DataSample("S-3", "cam-1", 100, SampleStatus.READY),
            new DataSample("S-4", "cam-3", 50, SampleStatus.ERROR)
    );

    @Test
    void countByStatusReturnsCorrectMap() {
        Map<SampleStatus, Integer> counts = analytics.countByStatus(samples);
        assertEquals(2, counts.get(SampleStatus.READY));
        assertEquals(1, counts.get(SampleStatus.NEW));
        assertEquals(1, counts.get(SampleStatus.ERROR));
    }

    @Test
    void uniqueSourcesReturnsDistinctSet() {
        Set<String> sources = analytics.uniqueSources(samples);
        assertEquals(3, sources.size());
        assertTrue(sources.contains("cam-1"));
        assertTrue(sources.contains("cam-2"));
        assertTrue(sources.contains("cam-3"));
    }

    @Test
    void sortedSamplesDoesNotModifyOriginalAndSortsCorrectly() {
        List<DataSample> sorted = analytics.sortedSamples(samples);

        // Проверка сортировки: 50 (S-4), 100 (S-2), 100 (S-3), 200 (S-1)
        assertEquals("S-4", sorted.get(0).getId()); // 50
        assertEquals("S-2", sorted.get(1).getId()); // 100, id S-2 идет раньше S-3
        assertEquals("S-3", sorted.get(2).getId()); // 100
        assertEquals("S-1", sorted.get(3).getId()); // 200

        // Проверка, что исходный список не изменился
        assertEquals("S-2", samples.get(0).getId()); 
    }
}