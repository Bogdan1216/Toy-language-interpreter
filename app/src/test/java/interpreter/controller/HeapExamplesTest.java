package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.stmt.IStmt;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.repository.Repository;
import interpreter.view.Examples;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HeapExamplesTest {

    @TempDir
    Path tempDir;

    private PrgState run(IStmt program, String logName)
            throws MyException {

        PrgState state = PrgState.of(program);

        var repository = new Repository(
                state,
                tempDir.resolve(logName).toString());

        new Controller(repository, false).allStep();

        return state;
    }

    @Test
    void exampleSixAllocatesNestedReferences() throws MyException {
        PrgState state = run(Examples.EX6, "log6.txt");

        assertEquals(
                List.of(
                        new RefValue(1, new IntType()),
                        new RefValue(2,
                                new RefType(new IntType()))),
                state.getOut().toList());

        assertEquals(
                new IntValue(20),
                state.getHeap().get(1));

        assertEquals(
                new RefValue(1, new IntType()),
                state.getHeap().get(2));
    }

    @Test
    void exampleSevenReadsHeapValues() throws MyException {
        PrgState state = run(Examples.EX7, "log7.txt");

        assertEquals(
                List.of(new IntValue(20), new IntValue(25)),
                state.getOut().toList());
    }

    @Test
    void exampleEightWritesToHeap() throws MyException {
        PrgState state = run(Examples.EX8, "log8.txt");

        assertEquals(
                List.of(new IntValue(20), new IntValue(35)),
                state.getOut().toList());

        assertEquals(
                new IntValue(30),
                state.getHeap().get(1));
    }

    @Test
    void exampleNineUsesSafeGarbageCollector() throws MyException {
        PrgState state = run(Examples.EX9, "log9.txt");

        assertEquals(
                List.of(new IntValue(20)),
                state.getOut().toList());

        assertEquals(
                new IntValue(20),
                state.getHeap().get(1));

        assertEquals(
                new RefValue(1, new IntType()),
                state.getHeap().get(2));
    }

    @Test
    void exampleTenExecutesWhileLoop() throws MyException {
        PrgState state = run(Examples.EX10, "log10.txt");

        assertEquals(
                List.of(
                        new IntValue(4),
                        new IntValue(3),
                        new IntValue(2),
                        new IntValue(1),
                        new IntValue(0)),
                state.getOut().toList());

        assertTrue(state.getExeStack().isEmpty());
    }

    @Test
    void logContainsHeapSection() throws Exception {
        run(Examples.EX6, "heap.log");

        String log = Files.readString(
                tempDir.resolve("heap.log"));

        assertTrue(log.contains("Heap:"));
        assertTrue(log.contains("1 --> 20"));
        assertTrue(log.contains("2 --> (1, int)"));
    }

    @Test
    void logShowsGarbageCollectionAfterEachStep()
            throws Exception {

        run(Examples.EX9, "gc.log");

        String log = Files.readString(
                tempDir.resolve("gc.log"));

        // The value at address 1 must survive collection
        // because it is reachable through address 2.
        assertTrue(log.contains("1 --> 20"));
        assertTrue(log.contains("2 --> (1, int)"));
        assertTrue(log.contains("3 --> 30"));

        // Before and after GC, the Heap section is logged.
        long heapSections = log.lines()
                .filter("Heap:"::equals)
                .count();

        assertTrue(heapSections > 2);
    }
}