package edu.course.lab06;

import org.junit.jupiter.api.Test;
import java.util.NoSuchElementException;
import static org.junit.jupiter.api.Assertions.*;

class StackTest {

    @Test
    void stackWorksWithStrings() {
        Stack<String> stack = new Stack<>();
        assertTrue(stack.isEmpty());
        
        stack.push("A");
        stack.push("B");
        
        assertEquals(2, stack.size());
        assertEquals("B", stack.peek());
        assertEquals("B", stack.pop());
        assertEquals("A", stack.pop());
        assertTrue(stack.isEmpty());
    }

    @Test
    void stackWorksWithIntegers() {
        Stack<Integer> stack = new Stack<>();
        stack.push(10);
        stack.push(20);
        
        assertEquals(20, stack.pop());
        assertEquals(10, stack.peek());
        assertEquals(1, stack.size());
    }

    @Test
    void emptyStackThrowsException() {
        Stack<String> stack = new Stack<>();
        assertThrows(NoSuchElementException.class, stack::pop);
        assertThrows(NoSuchElementException.class, stack::peek);
    }

    @Test
    void pushNullThrowsException() {
        Stack<String> stack = new Stack<>();
        assertThrows(IllegalArgumentException.class, () -> stack.push(null));
    }
}