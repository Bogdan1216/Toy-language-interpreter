package interpreter.controller;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.stmt.IStmt;
import interpreter.model.value.IntValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import interpreter.model.stmt.*;
import interpreter.model.exp.ValueExp;
import interpreter.model.value.StringValue;
import java.nio.file.Files;

import java.nio.file.Path;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicReference;

class ControllerTest {

    @TempDir
    Path tempDir;

    private PrgState run(IStmt program) throws Exception {
        PrgState state = PrgState.of(program);
        var repo = new Repository(
                state, tempDir.resolve("test.log").toString());

        new Controller(repo, false).allStep();
        return state;
    }

    @Test
    void example1PrintsTwo() throws Exception {
        PrgState state = run(Examples.EX1);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(2), state.getOut().get(0));
    }

    @Test
    void example2PrintsEighteen() throws Exception {
        PrgState state = run(Examples.EX2);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(18), state.getOut().get(0));
    }

    @Test
    void example3PrintsTwo() throws Exception {
        PrgState state = run(Examples.EX3);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(2), state.getOut().get(0));
    }

    @Test
    void example5PrintsFive() throws Exception {
        PrgState state = run(Examples.EX5);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(5), state.getOut().get(0));
    }

    @Test
    void oneStepOnEmptyStackThrows() throws Exception {
        PrgState state = run(Examples.EX1);

        assertThrows(
                StatementException.class,
                state::oneStep);
    }


    @Test
    void executionFailureClosesOpenFiles() throws Exception {
        Path input = tempDir.resolve("invalid.in");
        Files.writeString(input, "invalid-number\n");

        var fileExp = new ValueExp(
                new StringValue(input.toString()));

        IStmt program = new CompStmt(
                new VarDeclStmt("x", new interpreter.model.type.IntType()),
                new CompStmt(
                        new OpenRFileStmt(fileExp),
                        new ReadFileStmt(fileExp, "x")));

        PrgState state = PrgState.of(program);

        var controller = new Controller(
                new Repository(
                        state,
                        tempDir.resolve("failure.log").toString()),
                false);

        assertThrows(MyException.class, controller::allStep);

        assertTrue(state.getFileTable().toMap().isEmpty());
    }

    @Test
    void interruptedExecutionClosesOpenFiles() throws Exception {
        Path input = tempDir.resolve("interrupt.in");
        Files.writeString(input, "15\n");
        var fileExp = new ValueExp(new StringValue(input.toString()));
        PrgState state = PrgState.of(new CompStmt(
                new OpenRFileStmt(fileExp), new NopStmt()));
        var opened = new AtomicReference<BufferedReader>();
        var repo = new Repository(state, tempDir.resolve("interrupt.log").toString()) {
            @Override
            public void logPrgStateExec(PrgState program) throws MyException {
                super.logPrgStateExec(program);
                if (opened.get() == null && !program.getFileTable().toMap().isEmpty()) {
                    opened.set(program.getFileTable().toMap().values().iterator().next());
                    Thread.currentThread().interrupt();
                }
            }
        };

        try {
            assertThrows(InterruptedException.class,
                    () -> new Controller(repo, false).allStep());
            assertTrue(state.getFileTable().toMap().isEmpty());
            assertNotNull(opened.get());
            assertThrows(IOException.class, () -> opened.get().readLine());
        } finally {
            Thread.interrupted();
            if (opened.get() != null) opened.get().close();
        }
    }

}
