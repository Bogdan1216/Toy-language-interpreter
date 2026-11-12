package interpreter.model.adt;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.exceptions.ADTException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MyDictionaryTest {
    private IDictionary<String, Integer> dict;

    @BeforeEach
    void setUp() {
        dict = new MyDictionary<>();
    }

    @Test
    void putThenLookupReturnsValue() throws ADTException {
        dict.put("a", 5);
        assertTrue(dict.isDefined("a"));
        assertEquals(5, dict.lookup("a"));
    }

    @Test
    void updateChangesExistingValue() throws ADTException {
        dict.put("a", 5);
        dict.update("a", 7);
        assertEquals(7, dict.lookup("a"));
    }

    @Test
    void lookupOfMissingKeyThrows() {
        assertThrows(ADTException.class, () -> dict.lookup("x"));
    }

    @Test
    void updateOfMissingKeyThrows() {

        assertThrows(ADTException.class, () -> dict.update("x", 1));
    }

    @Test
    void removeDeletesExistingKey() throws ADTException {
        dict.put("a", 10);

        dict.remove("a");

        assertFalse(dict.isDefined("a"));
        assertThrows(ADTException.class,
                () -> dict.lookup("a"));
    }

    @Test
    void removeOfMissingKeyThrows() {
        assertThrows(ADTException.class,
                () -> dict.remove("missing"));
    }

    @Test
    void toMapContainsDictionaryEntries() {
        dict.put("a", 10);
        dict.put("b", 20);

        assertEquals(2, dict.toMap().size());
        assertEquals(10, dict.toMap().get("a"));
        assertEquals(20, dict.toMap().get("b"));
    }

    @Test
    void toMapReturnsAnIndependentUnmodifiableCopy() {
        dict.put("a", 10);

        var snapshot = dict.toMap();

        assertThrows(UnsupportedOperationException.class,
                () -> snapshot.put("b", 20));

        dict.put("c", 30);

        assertFalse(snapshot.containsKey("c"));
        assertTrue(dict.isDefined("c"));
    }

}