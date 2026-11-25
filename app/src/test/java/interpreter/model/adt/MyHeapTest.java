package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class MyHeapTest {

    private IHeap heap;

    @BeforeEach
    void setUp() {
        heap = new MyHeap();
    }

    @Test
    void allocationStartsAtAddressOne() {
        assertEquals(1, heap.allocate(new IntValue(10)));
        assertEquals(2, heap.allocate(new IntValue(20)));
        assertEquals(3, heap.allocate(new IntValue(30)));
    }

    @Test
    void getReturnsStoredValue() throws ADTException {
        int address = heap.allocate(new IntValue(20));

        assertEquals(new IntValue(20), heap.get(address));
    }

    @Test
    void getMissingAddressThrows() {
        assertThrows(
                ADTException.class,
                () -> heap.get(99));
    }

    @Test
    void updateChangesExistingLocation() throws ADTException {
        int address = heap.allocate(new IntValue(20));

        heap.update(address, new IntValue(30));

        assertEquals(new IntValue(30), heap.get(address));
    }

    @Test
    void updateMissingAddressThrows() {
        assertThrows(
                ADTException.class,
                () -> heap.update(99, new IntValue(30)));
    }

    @Test
    void addressZeroIsNotAllocated() {
        assertFalse(heap.isDefined(0));
    }

    @Test
    void getContentReturnsIndependentUnmodifiableCopy() {
        heap.allocate(new IntValue(10));

        var snapshot = heap.getContent();

        assertThrows(
                UnsupportedOperationException.class,
                () -> snapshot.put(2, new IntValue(20)));

        heap.allocate(new IntValue(30));

        assertEquals(1, snapshot.size());
        assertEquals(2, heap.getContent().size());
    }

    @Test
    void removedAddressesAreNotReused() {
        heap.allocate(new IntValue(10));
        heap.allocate(new IntValue(20));

        heap.setContent(Map.of(2, new IntValue(20)));

        assertEquals(3, heap.allocate(new IntValue(30)));
    }
}