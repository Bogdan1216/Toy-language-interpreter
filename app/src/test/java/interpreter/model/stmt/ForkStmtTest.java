package interpreter.model.stmt;

import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ForkStmtTest {


    // Verifies that fork creates a child with a unique ID,
    // an independent execution stack and symbol table,
    // while sharing the heap, output, and file table.
    // Also checks that changing a variable in the child
    // does not affect the parent.
    @Test
    void forkCopiesSymbolTableAndSharesOtherStructures()
            throws Exception {

        PrgState parent = PrgState.of(new NopStmt());

        new VarDeclStmt(
                "v", new IntType()).execute(parent);

        PrgState child = new ForkStmt(
                new AssignStmt(
                        "v",
                        new ValueExp(new IntValue(32))))
                .execute(parent)
                .orElseThrow();

        assertNotEquals(parent.getId(), child.getId());

        assertNotSame(
                parent.getExeStack(),
                child.getExeStack());

        assertNotSame(
                parent.getSymTable(),
                child.getSymTable());

        assertSame(parent.getHeap(), child.getHeap());
        assertSame(parent.getOut(), child.getOut());
        assertSame(
                parent.getFileTable(),
                child.getFileTable());

        child.oneStep();

        assertEquals(
                new IntValue(32),
                child.getSymTable().lookup("v"));

        assertEquals(
                new IntValue(0),
                parent.getSymTable().lookup("v"));
    }

    @Test
    void nestedForkCreatesGrandchild()
            throws Exception {

        PrgState parent = PrgState.of(new NopStmt());

        PrgState child = new ForkStmt(
                new ForkStmt(new NopStmt()))
                .execute(parent)
                .orElseThrow();

        PrgState grandchild =
                child.oneStep().orElseThrow();

        assertNotEquals(parent.getId(), child.getId());
        assertNotEquals(child.getId(), grandchild.getId());
        assertSame(parent.getHeap(), grandchild.getHeap());
    }
}
