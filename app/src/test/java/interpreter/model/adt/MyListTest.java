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
}