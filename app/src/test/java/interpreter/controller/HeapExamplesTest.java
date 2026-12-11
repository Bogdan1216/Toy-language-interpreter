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
import interpreter.model.stmt.NopStmt;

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
            throws Exception {

        PrgState state = PrgState.of(program);

        var repository = new Repository(
                state,
                tempDir.resolve(logName).toString());

        new Controller(repository, false).allStep();

        return state;
    }

    @Test
    void exampleSixAllocatesNestedReferences() throws Exception {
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
    void exampleSevenReadsHeapValues() throws Exception {
        PrgState state = run(Examples.EX7, "log7.txt");

        assertEquals(
                List.of(new IntValue(20), new IntValue(25)),
                state.getOut().toList());
    }

    @Test
    void exampleEightWritesToHeap() throws Exception {
        PrgState state = run(Examples.EX8, "log8.txt");

        assertEquals(
                List.of(new IntValue(20), new IntValue(35)),
                state.getOut().toList());

        assertEquals(
                new IntValue(30),
                state.getHeap().get(1));
    }

    @Test
    void exampleNineUsesSafeGarbageCollector() throws Exception {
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
    void exampleTenExecutesWhileLoop() throws Exception {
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
    void garbageCollectionRunsBeforeEachRound()
            throws Exception {

        IStmt program = new CompStmt(
                new VarDeclStmt(
                        "v",
                        new RefType(new IntType())),
                new CompStmt(
                        new NewStmt(
                                "v",
                                new ValueExp(new IntValue(20))),
                        new CompStmt(
                                new NewStmt(
                                        "v",
                                        new ValueExp(new IntValue(30))),
                                new NopStmt())));

        PrgState state = run(program, "gc.log");

        String log = Files.readString(
                tempDir.resolve("gc.log"));

        assertTrue(log.contains("1 --> 20"));
        assertTrue(log.contains("2 --> 30"));

        assertEquals(
                Map.of(2, new IntValue(30)),
                state.getHeap().getContent());
    }
}
