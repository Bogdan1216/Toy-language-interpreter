package interpreter.model.stmt;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IntType;
import interpreter.model.type.BoolType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

class FileStmtTest {

    @TempDir
    Path tempDir;

    private PrgState state;

    @BeforeEach
    void setUp() {
        state = PrgState.of(new NopStmt());
    }

    private ValueExp fileExpression(Path path) {
        return new ValueExp(
                new StringValue(path.toString()));
    }

    private Path createFile(String content) throws IOException {
        Path file = tempDir.resolve("test.in");
        Files.writeString(file, content);
        return file;
    }

    @Test
    void openFileAddsReaderToFileTable() throws Exception {
        Path file = createFile("15\n50\n");
        var exp = fileExpression(file);

        new OpenRFileStmt(exp).execute(state);

        assertTrue(state.getFileTable().isDefined(
                new StringValue(file.toString())));

        new CloseRFileStmt(exp).execute(state);
    }

    @Test
    void openingFileTwiceThrows() throws Exception {
        Path file = createFile("15\n");
        var exp = fileExpression(file);

        new OpenRFileStmt(exp).execute(state);

        try {
            assertThrows(StatementException.class,
                    () -> new OpenRFileStmt(exp).execute(state));
        } finally {
            new CloseRFileStmt(exp).execute(state);
        }
    }

    @Test
    void concurrentOpensOfSameFileHaveExactlyOneWinner() throws Exception {
        var exp = fileExpression(createFile("15\n"));
        var start = new CountDownLatch(1);
        var ready = new CountDownLatch(16);
        var attempts = new ArrayList<Future<Boolean>>();

        try (var executor = Executors.newFixedThreadPool(16)) {
            for (int i = 0; i < 16; i++) {
                PrgState thread = PrgState.of(new NopStmt());
                thread.setFileTable(state.getFileTable());
                attempts.add(executor.submit(() -> {
                    ready.countDown();
                    if (!start.await(5, TimeUnit.SECONDS))
                        throw new AssertionError("start signal not received");
                    try {
                        new OpenRFileStmt(exp).execute(thread);
                        return true;
                    } catch (StatementException e) {
                        assertTrue(e.getMessage().contains("already open"));
                        return false;
                    }
                }));
            }
            try {
                assertTrue(ready.await(5, TimeUnit.SECONDS));
            } finally {
                start.countDown();
            }

            int successful = 0;
            for (var attempt : attempts)
                if (attempt.get(5, TimeUnit.SECONDS)) successful++;

            assertEquals(1, successful);
            assertEquals(1, state.getFileTable().toMap().size());
        } finally {
            for (var reader : state.getFileTable().toMap().values())
                reader.close();
        }
    }

    @Test
    void openingMissingFileThrows() {
        Path missing = tempDir.resolve("missing.in");

        assertThrows(StatementException.class,
                () -> new OpenRFileStmt(
                        fileExpression(missing)).execute(state));
    }

    @Test
    void openingNonStringExpressionThrows() {
        assertThrows(StatementException.class,
                () -> new OpenRFileStmt(
                        new ValueExp(new IntValue(1))).execute(state));
    }

    @Test
    void readFileReadsConsecutiveIntegers() throws Exception {
        Path file = createFile("15\n50\n");
        var exp = fileExpression(file);

        new VarDeclStmt("x", new IntType()).execute(state);
        new OpenRFileStmt(exp).execute(state);

        try {
            new ReadFileStmt(exp, "x").execute(state);
            assertEquals(new IntValue(15),
                    state.getSymTable().lookup("x"));

            new ReadFileStmt(exp, "x").execute(state);
            assertEquals(new IntValue(50),
                    state.getSymTable().lookup("x"));
        } finally {
            new CloseRFileStmt(exp).execute(state);
        }
    }

    @Test
    void readingEndOfFileAssignsZero() throws Exception {
        Path file = createFile("");
        var exp = fileExpression(file);

        new VarDeclStmt("x", new IntType()).execute(state);
        new OpenRFileStmt(exp).execute(state);

        try {
            new ReadFileStmt(exp, "x").execute(state);
            assertEquals(new IntValue(0),
                    state.getSymTable().lookup("x"));
        } finally {
            new CloseRFileStmt(exp).execute(state);
        }
    }

    @Test
    void readingInvalidIntegerThrows() throws Exception {
        Path file = createFile("not-a-number\n");
        var exp = fileExpression(file);

        new VarDeclStmt("x", new IntType()).execute(state);
        new OpenRFileStmt(exp).execute(state);

        try {
            assertThrows(StatementException.class,
                    () -> new ReadFileStmt(exp, "x").execute(state));
        } finally {
            new CloseRFileStmt(exp).execute(state);
        }
    }

    @Test
    void readingIntoUndeclaredVariableThrows() throws Exception {
        Path file = createFile("15\n");

        assertThrows(StatementException.class,
                () -> new ReadFileStmt(
                        fileExpression(file), "x").execute(state));
    }

    @Test
    void readingIntoNonIntegerVariableThrows() throws Exception {
        Path file = createFile("15\n");
        new VarDeclStmt("x", new BoolType()).execute(state);

        assertThrows(StatementException.class,
                () -> new ReadFileStmt(
                        fileExpression(file), "x").execute(state));
    }

    @Test
    void readingUnopenedFileThrows() throws Exception {
        Path file = createFile("15\n");
        new VarDeclStmt("x", new IntType()).execute(state);

        assertThrows(StatementException.class,
                () -> new ReadFileStmt(
                        fileExpression(file), "x").execute(state));
    }

    @Test
    void readingWithNonStringFileNameThrows() throws MyException {
        new VarDeclStmt("x", new IntType()).execute(state);

        assertThrows(StatementException.class,
                () -> new ReadFileStmt(
                        new ValueExp(new BoolValue(true)),
                        "x").execute(state));
    }

    @Test
    void closeFileRemovesReader() throws Exception {
        Path file = createFile("15\n");
        var exp = fileExpression(file);

        new OpenRFileStmt(exp).execute(state);
        new CloseRFileStmt(exp).execute(state);

        assertFalse(state.getFileTable().isDefined(
                new StringValue(file.toString())));
    }

    @Test
    void closingUnopenedFileThrows() {
        Path missing = tempDir.resolve("missing.in");

        assertThrows(StatementException.class,
                () -> new CloseRFileStmt(
                        fileExpression(missing)).execute(state));
    }

    @Test
    void closingNonStringExpressionThrows() {
        assertThrows(StatementException.class,
                () -> new CloseRFileStmt(
                        new ValueExp(new IntValue(1))).execute(state));
    }


    @Test
    void openingMissingFilePreservesOriginalCause() {
        Path missing = tempDir.resolve("missing.in");

        StatementException exception = assertThrows(
                StatementException.class,
                () -> new OpenRFileStmt(
                        fileExpression(missing)).execute(state));

        assertInstanceOf(
                java.io.FileNotFoundException.class,
                exception.getCause());
    }

}
