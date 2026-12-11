package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;

import java.util.Optional;


// Regular statements return Optional.empty(), while ForkStmt
// returns Optional.of(child) when creating a new program state.
public interface IStmt {
    Optional<PrgState> execute(PrgState state)
            throws MyException;
}