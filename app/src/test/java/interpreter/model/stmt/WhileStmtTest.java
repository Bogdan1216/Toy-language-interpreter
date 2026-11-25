package interpreter.model.stmt;

import interpreter.controller.Controller;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.*;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import interpreter.repository.Repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WhileStmtTest {

    @TempDir
    Path tempDir;

    private PrgState runLoop(int initialValue) throws MyException {
        IStmt program = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new CompStmt(
                        new AssignStmt(
                                "v",
                                new ValueExp(new IntValue(initialValue))),
                        new WhileStmt(
                                new RelationalExp(
                                        RelOp.GT,
                                        new VarExp("v"),
                                        new ValueExp(new IntValue(0))),
                                new CompStmt(
                                        new PrintStmt(new VarExp("v")),
                                        new AssignStmt(
                                                "v",
                                                new ArithExp(
                                                        ArithOp.SUB,
                                                        new VarExp("v"),
                                                        new ValueExp(
                                                                new IntValue(1))))))));

        PrgState state = PrgState.of(program);
        var repository = new Repository(
                state, tempDir.resolve("while.log").toString());

        new Controller(repository, false).allStep();

        return state;
    }

    @Test
    void whileRunsZeroTimes() throws MyException {
        assertEquals(
                List.of(),
                runLoop(0).getOut().toList());
    }

    @Test
    void whileRunsOnce() throws MyException {
        assertEquals(
                List.of(new IntValue(1)),
                runLoop(1).getOut().toList());
    }

    @Test
    void whileRunsMultipleTimes() throws MyException {
        assertEquals(
                List.of(
                        new IntValue(3),
                        new IntValue(2),
                        new IntValue(1)),
                runLoop(3).getOut().toList());
    }

    @Test
    void nonBooleanConditionThrows() {
        PrgState state = PrgState.of(new NopStmt());

        var loop = new WhileStmt(
                new ValueExp(new IntValue(1)),
                new NopStmt());

        assertThrows(
                StatementException.class,
                () -> loop.execute(state));
    }
}