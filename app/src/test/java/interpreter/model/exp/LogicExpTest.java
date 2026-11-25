package interpreter.model.exp;
import interpreter.model.adt.MyHeap;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LogicExpTest {
    private final IDictionary<String, IValue> symTable = new MyDictionary<>();

    private static IExp bool(boolean b) {

        return new ValueExp(new BoolValue(b));
    }

    @ParameterizedTest
    @CsvSource({
            "AND,true,true,true", "AND,true,false,false", "AND,false,false,false",
            "OR,true,false,true", "OR,false,false,false", "OR,false,true,true"})
    void evaluatesAndOr(LogicOp op, boolean a, boolean b, boolean expected) throws MyException {
        assertEquals(new BoolValue(expected), new LogicExp(op, bool(a), bool(b)).eval(symTable, new MyHeap()));
    }

    @Test
    void nonBooleanOperandThrows() {
        IExp e = new LogicExp(LogicOp.AND, new ValueExp(new IntValue(1)), bool(true));
        assertThrows(ExpressionException.class, () -> e.eval(symTable, new MyHeap()));
    }
}