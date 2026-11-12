package interpreter.repository;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.controller.Controller;
import interpreter.model.PrgState;
import interpreter.view.Examples;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

class RepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void logContainsFourSectionsInCorrectOrder() throws Exception {
        Path log = tempDir.resolve("state.log");
        var repository = new Repository(
                PrgState.of(Examples.EX1), log.toString());

        repository.logPrgStateExec();
        String content = Files.readString(log);

        int stack = content.indexOf("ExeStack:");
        int symbols = content.indexOf("SymTable:");
        int out = content.indexOf("Out:");
        int files = content.indexOf("FileTable:");

        assertTrue(stack >= 0);
        assertTrue(stack < symbols);
        assertTrue(symbols < out);
        assertTrue(out < files);
    }

    @Test
    void loggingAppendsInsteadOfOverwriting() throws Exception {
        Path log = tempDir.resolve("append.log");
        var repository = new Repository(
                PrgState.of(Examples.EX1), log.toString());

        repository.logPrgStateExec();
        repository.logPrgStateExec();

        String content = Files.readString(log);

        assertEquals(2,
                content.split("ExeStack:", -1).length - 1);
    }

    @Test
    void controllerLogsInitialAndFinalStates() throws Exception {
        Path log = tempDir.resolve("execution.log");
        var repository = new Repository(
                PrgState.of(Examples.EX1), log.toString());

        new Controller(repository, false).allStep();

        String content = Files.readString(log);

        assertTrue(content.contains("ExeStack:"));
        assertTrue(content.contains("SymTable:"));
        assertTrue(content.contains("Out:\n2"));
        assertTrue(content.contains("FileTable:"));
    }
}
