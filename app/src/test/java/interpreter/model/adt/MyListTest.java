package interpreter.model.adt;

import static org.junit.jupiter.api.Assertions.*;

import interpreter.exceptions.ADTException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MyListTest {
    private IList<String> list;

    @BeforeEach
    void setUp() {

        list = new MyList<>();
    }

    @Test
    void addIncreasesSizeAndKeepsOrder() throws ADTException {
        list.add("a");
        list.add("b");
        assertEquals(2, list.size());
        assertEquals("a", list.get(0));
        assertEquals("b", list.get(1));
    }

    @Test
    void getOutOfBoundsThrows() {

        assertThrows(ADTException.class, () -> list.get(0));
    }

    @Test
    void toListPreservesInsertionOrder() {
        list.add("a");
        list.add("b");
        list.add("c");

        assertEquals(
                java.util.List.of("a", "b", "c"),
                list.toList());
    }

    @Test
    void toListReturnsAnIndependentUnmodifiableCopy() {
        list.add("a");

        var snapshot = list.toList();

        assertThrows(UnsupportedOperationException.class,
                () -> snapshot.add("b"));

        list.add("c");

        assertEquals(java.util.List.of("a"), snapshot);
        assertEquals(java.util.List.of("a", "c"), list.toList());
    }

}