package interpreter.model;

import interpreter.exceptions.StatementException;
import interpreter.model.stmt.NopStmt;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PrgStateTest {

    @Test
    void statesHaveDistinctIds() {
        PrgState first = PrgState.of(new NopStmt());
        PrgState second = PrgState.of(new NopStmt());

        assertNotEquals(first.getId(), second.getId());
    }

    @Test
    void oneStepExecutesOneStatement() throws Exception {
        PrgState state = PrgState.of(new NopStmt());

        assertTrue(state.isNotCompleted());
        assertTrue(state.oneStep().isEmpty());
        assertFalse(state.isNotCompleted());
    }

    @Test
    void emptyStackThrows() throws Exception {
        PrgState state = PrgState.of(new NopStmt());
        state.oneStep();

        assertThrows(
                StatementException.class,
                state::oneStep);
    }

    @Test
    void logsContainStateId() {
        PrgState state = PrgState.of(new NopStmt());

        assertTrue(state.toLogString().startsWith(
                "Id: " + state.getId()));

        assertTrue(state.toString().startsWith(
                "Id: " + state.getId()));
    }
}