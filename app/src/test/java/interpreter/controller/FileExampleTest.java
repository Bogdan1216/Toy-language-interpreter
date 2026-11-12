package interpreter.controller;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.model.PrgState;
import interpreter.model.value.IntValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

class FileExampleTest {

    @TempDir
    Path tempDir;

    private PrgState runFileExample(String content) throws Exception {
        Path input = tempDir.resolve("test.in");
        Path log = tempDir.resolve("example.log");

        Files.writeString(input, content);

        PrgState state = PrgState.of(
                Examples.fileExample(input.toString()));

        var controller = new Controller(
                new Repository(state, log.toString()),
                false);

        controller.allStep();

        assertTrue(state.getExeStack().isEmpty());
        assertTrue(state.getFileTable().toMap().isEmpty());
        assertTrue(Files.readString(log).contains("FileTable:"));

        return state;
    }

    @Test
    void example4PrintsFifteenAndFifty() throws Exception {
        PrgState state = runFileExample("15\n50\n");

        assertEquals(2, state.getOut().size());
        assertEquals(new IntValue(15), state.getOut().get(0));
        assertEquals(new IntValue(50), state.getOut().get(1));
    }

    @Test
    void example4PrintsZerosForEmptyFile() throws Exception {
        PrgState state = runFileExample("");

        assertEquals(2, state.getOut().size());
        assertEquals(new IntValue(0), state.getOut().get(0));
        assertEquals(new IntValue(0), state.getOut().get(1));
    }
}
