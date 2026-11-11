package interpreter.model.value;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.model.type.StringType;
import org.junit.jupiter.api.Test;

import java.util.HashMap;

class StringValueTest {

    @Test
    void stringTypeHasEmptyDefaultValue() {
        assertEquals(
                new StringValue(""),
                new StringType().defaultValue());
    }

    @Test
    void stringValuesCompareByContent() {
        var first = new StringValue("test.in");
        var second = new StringValue("test.in");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void differentStringsAreNotEqual() {
        assertNotEquals(
                new StringValue("a.txt"),
                new StringValue("b.txt"));
    }

    @Test
    void stringValueWorksAsMapKey() {
        var map = new HashMap<StringValue, Integer>();

        map.put(new StringValue("test.in"), 10);

        assertEquals(10, map.get(new StringValue("test.in")));
    }

    @Test
    void stringValueHasCorrectTypeAndRepresentation() {
        var value = new StringValue("hello");

        assertEquals(new StringType(), value.getType());
        assertEquals("\"hello\"", value.toString());
    }
}
