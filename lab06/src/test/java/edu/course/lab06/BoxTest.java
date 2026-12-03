package edu.course.lab06;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BoxTest {

    @Test
    void boxStoresString() {
        Box<String> box = new Box<>("Hello");
        assertEquals("Hello", box.get());
        
        box.set("World");
        assertEquals("World", box.get());
    }

    @Test
    void boxStoresInteger() {
        Box<Integer> box = new Box<>(123);
        assertEquals(123, box.get());
    }
    
    
}