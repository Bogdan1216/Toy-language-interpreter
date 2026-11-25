package interpreter.controller;

import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Removes heap locations that are no longer reachable
 * from the reference values stored in the symbol table.
 */
public final class GarbageCollector {

    private GarbageCollector() {
    }

    /**
     * Finds the addresses directly referenced by the symbol table.
     */
    public static Set<Integer> getAddrFromSymTable(
            Collection<IValue> symTableValues) {

        return symTableValues.stream()
                .filter(value -> value instanceof RefValue)
                .map(value -> ((RefValue) value).address())
                .collect(Collectors.toSet());
    }

    /**
     * Unsafe collector: ignores references stored inside the heap.
     */
    public static Map<Integer, IValue> unsafeGarbageCollector(
            Set<Integer> symTableAddr,
            Map<Integer, IValue> heap) {

        return heap.entrySet().stream()
                .filter(entry -> symTableAddr.contains(entry.getKey()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue));
    }

    /**
     * Finds every heap address reachable directly or indirectly
     * from the symbol table.
     */
    public static Set<Integer> reachableAddresses(
            Set<Integer> roots,
            Map<Integer, IValue> heap) {

        Set<Integer> visited = new HashSet<>();
        Queue<Integer> toVisit = new ArrayDeque<>(roots);

        while (!toVisit.isEmpty()) {
            int address = toVisit.remove();

            // Address 0 is null; missing addresses cannot be reached.
            if (!heap.containsKey(address))
                continue;

            if (!visited.add(address))
                continue;

            IValue value = heap.get(address);

            if (value instanceof RefValue ref)
                toVisit.add(ref.address());
        }

        return visited;
    }

    /**
     * Safe collector: keeps all locations reachable from the roots,
     * including locations reached through other heap references.
     */
    public static Map<Integer, IValue> safeGarbageCollector(
            Set<Integer> symTableAddr,
            Map<Integer, IValue> heap) {

        Set<Integer> reachable =
                reachableAddresses(symTableAddr, heap);

        return heap.entrySet().stream()
                .filter(entry -> reachable.contains(entry.getKey()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue));
    }
}