package interpreter.model.type;

import interpreter.model.value.RefValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RefTypeTest {

    @Test
    void referenceTypeHasNullDefaultValue() {
        var type = new RefType(new IntType());

        assertEquals(
                new RefValue(0, new IntType()),
                type.defaultValue());
    }

    @Test
    void nestedReferenceTypesCompareByContent() {
        var first = new RefType(
                new RefType(new IntType()));

        var second = new RefType(
                new RefType(new IntType()));

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void nestedReferenceDiffersFromSimpleReference() {
        var simple = new RefType(new IntType());
        var nested = new RefType(simple);

        assertNotEquals(simple, nested);
    }

    @Test
    void referenceValueReturnsItsReferenceType() {
        var value = new RefValue(5, new IntType());

        assertEquals(
                new RefType(new IntType()),
                value.getType());
    }

    @Test
    void referenceValueHasCorrectStringRepresentation() {
        var value = new RefValue(2, new IntType());

        assertEquals("(2, int)", value.toString());
    }
}