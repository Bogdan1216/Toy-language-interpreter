package interpreter.model.stmt;

import interpreter.model.PrgState;
import interpreter.model.adt.MyStack;
import interpreter.exceptions.MyException;
import interpreter.model.adt.IDictionary;
import interpreter.model.type.IType;

import java.util.Optional;


// Creates a child program state with its own execution stack
// and a copy of the symbol table, while sharing the output,
// file table, and heap with the parent.
public record ForkStmt(IStmt stmt) implements IStmt {

    @Override
    public Optional<PrgState> execute(PrgState state) {

        PrgState child = new PrgState(
                new MyStack<>(),  // Independent execution stack
                state.getSymTable().copy(), // Independent symbol table
                state.getOut(),// Shared output
                state.getFileTable(),// Shared file table
                state.getHeap(),// Shared heap
                stmt  // Child's first statement
        );

        return Optional.of(child); // Return the new program state
    }

    @Override
    public String toString() {
        return "fork(" + stmt + ")";
    }


    @Override
    public IDictionary<String, IType> typecheck(
            IDictionary<String, IType> typeEnv)
            throws MyException {

        stmt.typecheck(typeEnv.copy());
        return typeEnv;
    }

}