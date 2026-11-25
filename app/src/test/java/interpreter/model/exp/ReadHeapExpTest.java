package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.stmt.NopStmt;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReadHeapExpTest {

    private PrgState state;

    @BeforeEach
    void setUp() {
        state = PrgState.of(new NopStmt());
    }

    @Test
    void readsStoredHeapValue() throws MyException {
        int address = state.getHeap().allocate(
                new IntValue(20));

        var expression = new ReadHeapExp(
                new ValueExp(
                        new RefValue(address, new IntType())));

        assertEquals(
                new IntValue(20),
                expression.eval(
                        state.getSymTable(),
                        state.getHeap()));
    }

    @Test
    void nonReferenceExpressionThrows() {
        var expression = new ReadHeapExp(
                new ValueExp(new IntValue(20)));

        assertThrows(
                ExpressionException.class,
                () -> expression.eval(
                        state.getSymTable(),
                        state.getHeap()));
    }

    @Test
    void missingHeapAddressThrows() {
        var expression = new ReadHeapExp(
                new ValueExp(
                        new RefValue(99, new IntType())));

        assertThrows(
                ExpressionException.class,
                () -> expression.eval(
                        state.getSymTable(),
                        state.getHeap()));
    }

    @Test
    void nestedHeapReadWorks() throws MyException {
        int first = state.getHeap().allocate(
                new IntValue(20));

        int second = state.getHeap().allocate(
                new RefValue(first, new IntType()));

        var expression = new ReadHeapExp(
                new ReadHeapExp(
                        new ValueExp(
                                new RefValue(
                                        second,
                                        new interpreter.model.type.RefType(
                                                new IntType())))));

        assertEquals(
                new IntValue(20),
                expression.eval(
                        state.getSymTable(),
                        state.getHeap()));
    }
}