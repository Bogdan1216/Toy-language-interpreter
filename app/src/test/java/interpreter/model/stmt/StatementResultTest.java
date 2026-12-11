package interpreter.model.stmt;

import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.type.IntType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StatementResultTest {

    @TempDir
    Path tempDir;

    static Stream<IStmt> oldStatements() {
        var number = new ValueExp(new IntValue(7));
        var yes = new ValueExp(new BoolValue(true));
        var no = new ValueExp(new BoolValue(false));
        var file = new VarExp("file");
        return Stream.of(
                new AssignStmt("v", number),
                new CloseRFileStmt(file),
                new CompStmt(new NopStmt(), new NopStmt()),
                new IfStmt(yes, new NopStmt(), new NopStmt()),
                new IfStmt(no, new NopStmt(), new NopStmt()),
                new NewStmt("r", number),
                new NopStmt(),
                new OpenRFileStmt(file),
                new PrintStmt(number),
                new ReadFileStmt(file, "v"),
                new VarDeclStmt("newVariable", new IntType()),
                new WhileStmt(yes, new NopStmt()),
                new WhileStmt(no, new NopStmt()),
                new WriteHeapStmt("r", number));
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("oldStatements")
    void oldStatementCreatesNoThread(IStmt statement) throws Exception {
        Path input = tempDir.resolve("input.in");
        Files.writeString(input, "15\n");
        PrgState state = PrgState.of(new NopStmt());
        state.getSymTable().put("v", new IntValue(0));
        state.getSymTable().put("file", new StringValue(input.toString()));
        int address = state.getHeap().allocate(new IntValue(0));
        state.getSymTable().put("r", new RefValue(address, new IntType()));

        try {
            if (statement instanceof ReadFileStmt || statement instanceof CloseRFileStmt)
                new OpenRFileStmt(new VarExp("file")).execute(state);

            assertEquals(Optional.empty(), statement.execute(state));
        } finally {
            for (var reader : state.getFileTable().toMap().values())
                reader.close();
        }
    }
}
