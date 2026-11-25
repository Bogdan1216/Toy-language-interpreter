package interpreter.controller;

import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class GarbageCollectorTest {

    @Test
    void extractsDirectReferencesFromSymbolTable() {
        List<IValue> values = List.of(
                new RefValue(2, new IntType()),
                new RefValue(3, new IntType()),
                new IntValue(10));

        assertEquals(
                Set.of(2, 3),
                GarbageCollector.getAddrFromSymTable(values));
    }

    @Test
    void unsafeCollectorRemovesIndirectlyReachableLocation() {
        Set<Integer> roots = Set.of(2, 3);

        Map<Integer, IValue> heap = Map.of(
                1, new IntValue(20),
                2, new RefValue(1, new IntType()),
                3, new IntValue(30));

        var result = GarbageCollector.unsafeGarbageCollector(
                roots, heap);

        assertEquals(Set.of(2, 3), result.keySet());

        // This is why the unsafe collector is incorrect.
        assertFalse(result.containsKey(1));
    }

    @Test
    void safeCollectorKeepsIndirectReferences() {
        Set<Integer> roots = Set.of(2, 3);

        Map<Integer, IValue> heap = Map.of(
                1, new IntValue(20),
                2, new RefValue(1, new IntType()),
                3, new IntValue(30),
                4, new IntValue(99));

        var result = GarbageCollector.safeGarbageCollector(
                roots, heap);

        assertEquals(Set.of(1, 2, 3), result.keySet());
        assertFalse(result.containsKey(4));
    }

    @Test
    void safeCollectorRemovesAllUnreachableLocations() {
        var result = GarbageCollector.safeGarbageCollector(
                Set.of(),
                Map.of(
                        1, new IntValue(10),
                        2, new IntValue(20)));

        assertTrue(result.isEmpty());
    }

    @Test
    void nullAddressIsNotReachable() {
        var result = GarbageCollector.reachableAddresses(
                Set.of(0),
                Map.of(1, new IntValue(20)));

        assertTrue(result.isEmpty());
    }

    @Test
    void collectorHandlesCycles() {
        Map<Integer, IValue> heap = Map.of(
                1, new RefValue(2, new IntType()),
                2, new RefValue(1, new IntType()),
                3, new IntValue(99));

        var result = GarbageCollector.safeGarbageCollector(
                Set.of(1), heap);

        assertEquals(Set.of(1, 2), result.keySet());
    }

    @Test
    void laboratoryEightExerciseKeepsAddressesTwoAndThree() {
        // SymTable:
        // a -> (3, Ref(int))
        // c -> (0, int)

        List<IValue> values = List.of(
                new RefValue(
                        3, new RefType(new IntType())),
                new RefValue(0, new IntType()));

        // Heap from Lab 8, Exercise 2.
        Map<Integer, IValue> heap = Map.of(
                1, new IntValue(7),
                2, new IntValue(8),
                3, new RefValue(2, new IntType()),
                4, new RefValue(1, new IntType()),
                5, new RefValue(
                        4, new RefType(new IntType())));

        Set<Integer> roots =
                GarbageCollector.getAddrFromSymTable(values);

        var unsafe = GarbageCollector.unsafeGarbageCollector(
                roots, heap);

        var safe = GarbageCollector.safeGarbageCollector(
                roots, heap);

        assertEquals(Set.of(3), unsafe.keySet());
        assertEquals(Set.of(2, 3), safe.keySet());
    }
}