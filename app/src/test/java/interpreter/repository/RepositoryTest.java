package interpreter.repository;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.controller.Controller;
import interpreter.model.PrgState;
import interpreter.view.Examples;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

class RepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void logContainsAllSectionsInCorrectOrder()
            throws Exception {

        Path log = tempDir.resolve("state.log");
        PrgState state = PrgState.of(Examples.EX1);

        var repository = new Repository(
                state, log.toString());

        repository.logPrgStateExec(state);
        String content = Files.readString(log);

        int id = content.indexOf("Id:");
        int stack = content.indexOf("ExeStack:");
        int symbols = content.indexOf("SymTable:");
        int out = content.indexOf("Out:");
        int files = content.indexOf("FileTable:");
        int heap = content.indexOf("Heap:");

        assertEquals(0, id);
        assertTrue(id < stack);
        assertTrue(stack < symbols);
        assertTrue(symbols < out);
        assertTrue(out < files);
        assertTrue(files < heap);
    }

    @Test
    void loggingAppendsInsteadOfOverwriting()
            throws Exception {

        Path log = tempDir.resolve("append.log");
        PrgState state = PrgState.of(Examples.EX1);

        var repository = new Repository(
                state, log.toString());

        repository.logPrgStateExec(state);
        repository.logPrgStateExec(state);

        String content = Files.readString(log);

        assertEquals(
                2,
                content.split("ExeStack:", -1).length - 1);

        assertEquals(
                2,
                content.split("Id:", -1).length - 1);
    }

    @Test
    void controllerLogsInitialAndFinalStates()
            throws Exception {

        Path log = tempDir.resolve("execution.log");
        PrgState state = PrgState.of(Examples.EX1);

        var repository = new Repository(
                state, log.toString());

        new Controller(repository, false).allStep();

        String content = Files.readString(log);

        assertTrue(content.contains(
                "Id: " + state.getId()));

        assertTrue(content.contains("ExeStack:"));
        assertTrue(content.contains("SymTable:"));
        assertTrue(content.contains("Out:\n2"));
        assertTrue(content.contains("FileTable:"));
        assertTrue(content.contains("Heap:"));

        assertTrue(
                content.split("ExeStack:", -1).length > 2);
    }

    @Test
    void programListUsesIndependentCopies() {

        Path log = tempDir.resolve("list.log");

        PrgState first = PrgState.of(Examples.EX1);
        PrgState second = PrgState.of(Examples.EX2);

        var repository = new Repository(
                first, log.toString());

        List<PrgState> input = new ArrayList<>();
        input.add(first);
        input.add(second);

        repository.setPrgList(input);

        input.clear();

        assertEquals(2, repository.getPrgList().size());

        List<PrgState> result =
                repository.getPrgList();

        result.clear();

        assertEquals(2, repository.getPrgList().size());

        assertEquals(
                List.of(first, second),
                repository.getPrgList());
    }
}
