package interpreter.model.exp;
import interpreter.model.adt.MyHeap;
import static org.junit.jupiter.api.Assertions.*;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.model.adt.MyDictionary;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;

import org.junit.jupiter.api.Test;

class RelationalExpTest {

    private BoolValue evaluate(RelOp op, int left, int right) throws MyException {

        var exp = new RelationalExp(op, new ValueExp(new IntValue(left)), new ValueExp(new IntValue(right)));

        return (BoolValue) exp.eval(new MyDictionary<>(), new MyHeap());
    }

    @Test
    void lessThanWorks() throws MyException {
        assertEquals(new BoolValue(true), evaluate(RelOp.LT, 2, 3));
        assertEquals(new BoolValue(false), evaluate(RelOp.LT, 3, 2));
    }

    @Test
    void lessOrEqualWorks() throws MyException {
        assertEquals(new BoolValue(true), evaluate(RelOp.LE, 3, 3));
        assertEquals(new BoolValue(false), evaluate(RelOp.LE, 4, 3));
    }

    @Test
    void equalWorks() throws MyException {
        assertEquals(new BoolValue(true), evaluate(RelOp.EQ, 4, 4));
        assertEquals(new BoolValue(false), evaluate(RelOp.EQ, 4, 5));
    }

    @Test
    void notEqualWorks() throws MyException {
        assertEquals(new BoolValue(true), evaluate(RelOp.NE, 4, 5));
        assertEquals(new BoolValue(false), evaluate(RelOp.NE, 4, 4));
    }

    @Test
    void greaterThanWorks() throws MyException {
        assertEquals(new BoolValue(true), evaluate(RelOp.GT, 5, 3));
        assertEquals(new BoolValue(false), evaluate(RelOp.GT, 3, 5));
    }

    @Test
    void greaterOrEqualWorks() throws MyException {
        assertEquals(new BoolValue(true), evaluate(RelOp.GE, 5, 5));
        assertEquals(new BoolValue(false), evaluate(RelOp.GE, 3, 5));
    }

    @Test
    void nonIntegerFirstOperandThrows() {
        var exp = new RelationalExp(
                RelOp.LT,
                new ValueExp(new BoolValue(true)),
                new ValueExp(new IntValue(2)));

        assertThrows(ExpressionException.class,
                () -> exp.eval(new MyDictionary<>(), new MyHeap()));
    }

    @Test
    void nonIntegerSecondOperandThrows() {
        var exp = new RelationalExp(
                RelOp.GT,
                new ValueExp(new IntValue(2)),
                new ValueExp(new BoolValue(false)));

        assertThrows(ExpressionException.class,
                () -> exp.eval(new MyDictionary<>(), new MyHeap()));
    }
}
