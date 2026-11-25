package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.stmt.IStmt;
import interpreter.model.stmt.CompStmt;
import interpreter.model.stmt.NewStmt;
import interpreter.model.stmt.VarDeclStmt;
import interpreter.model.exp.ValueExp;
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
import java.util.Map;
import java.util.regex.Pattern;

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

        // Five execution steps: two compounds, a declaration and two allocations.
        // The second allocation makes address 1 unreachable.
        IStmt program = new CompStmt(
                new VarDeclStmt("v", new RefType(new IntType())),
                new CompStmt(
                        new NewStmt("v", new ValueExp(new IntValue(20))),
                        new NewStmt("v", new ValueExp(new IntValue(30)))));
        PrgState state = run(program, "gc.log");

        String log = Files.readString(
                tempDir.resolve("gc.log")).replace("\r\n", "\n");
        List<String> snapshots = Pattern.compile("(?m)^ExeStack:\\n").splitAsStream(log)
                .skip(1)
                .toList();

        // One initial snapshot, then exactly one before/after pair per step.
        assertEquals(11, snapshots.size());
        List<String> heaps = snapshots.stream()
                .map(snapshot -> snapshot.substring(
                        snapshot.indexOf("Heap:\n") + "Heap:\n".length()).strip())
                .toList();
        assertEquals(List.of(
                "", "", "", "", "", "", "",
                "1 --> 20", "1 --> 20",
                "1 --> 20\n2 --> 30", "2 --> 30"), heaps);

        for (int before = 1; before < snapshots.size(); before += 2) {
            String beforeGc = snapshots.get(before);
            String afterGc = snapshots.get(before + 1);
            assertEquals(
                    beforeGc.substring(0, beforeGc.indexOf("Heap:\n")),
                    afterGc.substring(0, afterGc.indexOf("Heap:\n")),
                    "GC must leave the other state structures unchanged");
        }
        assertTrue(snapshots.get(9).contains("v --> (2, int)\n"));
        assertEquals(Map.of(2, new IntValue(30)),
                state.getHeap().getContent());
    }
}
