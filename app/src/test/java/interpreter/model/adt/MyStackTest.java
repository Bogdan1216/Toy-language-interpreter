package interpreter.model.adt;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.exceptions.ADTException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MyStackTest {
    private IStack<Integer> stack;

    @BeforeEach
    void setUp() {

        stack = new MyStack<>();
    }

    @Test
    void popsInLifoOrder() throws ADTException {
        stack.push(1);
        stack.push(2);
        assertEquals(2, stack.pop());
        assertEquals(1, stack.pop());
        assertTrue(stack.isEmpty());
    }

    @Test
    void popOnEmptyStackThrows() {

        assertThrows(ADTException.class, () -> stack.pop());
    }


    @Test
    void toListPreservesTopToBottomOrder() {
        stack.push(1);
        stack.push(2);
        stack.push(3);

        assertEquals(
                java.util.List.of(3, 2, 1),
                stack.toList());
    }

    @Test
    void toListReturnsAnIndependentUnmodifiableCopy() {
        stack.push(1);

        var snapshot = stack.toList();

        assertThrows(UnsupportedOperationException.class,
                () -> snapshot.add(2));

        stack.push(3);

        assertEquals(java.util.List.of(1), snapshot);
        assertEquals(java.util.List.of(3, 1), stack.toList());
    }

}