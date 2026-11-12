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
