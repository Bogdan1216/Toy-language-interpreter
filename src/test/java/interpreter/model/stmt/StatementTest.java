package interpreter.model.stmt;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.exceptions.ADTException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyList;
import interpreter.model.adt.MyStack;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.type.BoolType;
import interpreter.model.type.IntType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StatementsTest {
    private PrgState state;

    @BeforeEach
    void setUp() throws ADTException {
        state = new PrgState(new MyStack<>(), new MyDictionary<>(), new MyList<>(), new NopStmt());
        state.getExeStack().pop();   // pornim cu stiva goală
    }

    private static ValueExp num(int n) {
        return new ValueExp(new IntValue(n));
    }

    private static ValueExp bool(boolean b) {
        return new ValueExp(new BoolValue(b));
    }

    // S1
    @Test
    void compStmtPushesSecondThenFirst() throws MyException {
        IStmt first = new NopStmt();
        IStmt second = new PrintStmt(num(1));
        new CompStmt(first, second).execute(state);
        assertSame(first, state.getExeStack().pop());
        assertSame(second, state.getExeStack().pop());
        assertTrue(state.getExeStack().isEmpty());
    }

    // S3
    @Test
    void varDeclAddsDefaultValue() throws MyException {
        new VarDeclStmt("v", new IntType()).execute(state);
        new VarDeclStmt("b", new BoolType()).execute(state);
        assertEquals(new IntValue(0), state.getSymTable().lookup("v"));
        assertEquals(new BoolValue(false), state.getSymTable().lookup("b"));
    }

    @Test
    void redeclaringAVariableThrows() throws MyException {
        new VarDeclStmt("v", new IntType()).execute(state);
        assertThrows(StatementException.class,
                () -> new VarDeclStmt("v", new IntType()).execute(state));
    }

    // S2
    @Test
    void assignUpdatesTheVariable() throws MyException {
        new VarDeclStmt("v", new IntType()).execute(state);
        new AssignStmt("v", num(2)).execute(state);
        assertEquals(new IntValue(2), state.getSymTable().lookup("v"));
    }

    @Test
    void assignToUndeclaredVariableThrows() {
        assertThrows(StatementException.class, () -> new AssignStmt("v", num(2)).execute(state));
    }

    @Test
    void assignWithTypeMismatchThrows() throws MyException {
        new VarDeclStmt("v", new IntType()).execute(state);
        assertThrows(StatementException.class,
                () -> new AssignStmt("v", bool(true)).execute(state));
    }

    // S4
    @Test
    void printAppendsToOut() throws MyException {
        new PrintStmt(num(7)).execute(state);
        assertEquals(1, state.getOut().size());
        assertEquals(new IntValue(7), state.getOut().get(0));
    }

    // S5
    @Test
    void ifPushesThenBranchWhenTrue() throws MyException {
        IStmt thenS = new PrintStmt(num(1));
        IStmt elseS = new PrintStmt(num(2));
        new IfStmt(bool(true), thenS, elseS).execute(state);
        assertSame(thenS, state.getExeStack().pop());
    }

    @Test
    void ifPushesElseBranchWhenFalse() throws MyException {
        IStmt thenS = new PrintStmt(num(1));
        IStmt elseS = new PrintStmt(num(2));
        new IfStmt(bool(false), thenS, elseS).execute(state);
        assertSame(elseS, state.getExeStack().pop());
    }

    @Test
    void ifWithNonBooleanConditionThrows() {
        assertThrows(StatementException.class,
                () -> new IfStmt(num(1), new NopStmt(), new NopStmt()).execute(state));
    }

    @Test
    void ifWithUndefinedVariableInConditionThrows() {
        assertThrows(MyException.class,
                () -> new IfStmt(new VarExp("z"), new NopStmt(), new NopStmt()).execute(state));
    }

    // S6
    @Test
    void nopChangesNothing() throws MyException {
        new NopStmt().execute(state);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(0, state.getOut().size());
    }
}