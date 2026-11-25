package interpreter.model.exp;
import interpreter.model.adt.MyHeap;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

class VarExpTest {
    @Test
    void returnsTheValueOfADeclaredVariable() throws MyException {
        IDictionary<String, IValue> symTable = new MyDictionary<>();
        symTable.put("a", new IntValue(2));
        assertEquals(new IntValue(2), new VarExp("a").eval(symTable, new MyHeap()));
    }

    @Test
    void undefinedVariableThrows() {
        IDictionary<String, IValue> symTable = new MyDictionary<>();
        var ex = assertThrows(ExpressionException.class, () -> new VarExp("y").eval(symTable, new MyHeap()));
        assertEquals("variable y is not defined", ex.getMessage());
    }
}