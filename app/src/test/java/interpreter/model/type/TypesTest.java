package interpreter.model.type;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

class TypesTest {
    @Test
    void intDefaultValueIsZero() {

        assertEquals(new IntValue(0), new IntType().defaultValue());
    }

    @Test
    void boolDefaultValueIsFalse() {

        assertEquals(new BoolValue(false), new BoolType().defaultValue());
    }

    @Test
    void typesAreComparedByKind() {
        assertEquals(new IntType(), new IntValue(3).getType());
        assertNotEquals(new IntType(), new BoolType());
    }
}