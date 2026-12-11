package interpreter.model.adt;

import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;

class MyHeapConcurrencyTest {

    @Test
    void concurrentAllocationsUseDistinctAddresses()
            throws Exception {

        IHeap heap = new MyHeap();

        List<Callable<Integer>> tasks =
                new ArrayList<>();

        for (int i = 0; i < 1000; i++) {
            int value = i;

            tasks.add(() ->
                    heap.allocate(new IntValue(value)));
        }

        try (var executor =
                     Executors.newFixedThreadPool(8)) {

            List<Future<Integer>> futures =
                    executor.invokeAll(tasks);

            List<Integer> addresses =
                    new ArrayList<>();

            for (Future<Integer> future : futures)
                addresses.add(future.get());

            assertEquals(
                    1000,
                    new HashSet<>(addresses).size());

            assertEquals(
                    1000,
                    heap.getContent().size());

            assertFalse(
                    heap.getContent().containsKey(0));
        }
    }

    @Test
    void dictionaryCopyIsIndependent()
            throws Exception {

        IDictionary<String, Integer> original =
                new MyDictionary<>();

        original.put("v", 10);

        IDictionary<String, Integer> copy =
                original.copy();

        copy.update("v", 32);

        assertEquals(10, original.lookup("v"));
        assertEquals(32, copy.lookup("v"));
    }
}