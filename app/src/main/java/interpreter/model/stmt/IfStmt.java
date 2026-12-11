package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.BoolValue;

import java.util.Optional;

public record IfStmt(
        IExp cond, IStmt thenS, IStmt elseS
) implements IStmt {

    @Override
    public Optional<PrgState> execute(PrgState state)
            throws MyException {

        if (!(cond.eval(
                state.getSymTable(),
                state.getHeap()) instanceof BoolValue(boolean c)))
            throw new StatementException(
                    "condition of if is not a boolean");

        state.getExeStack().push(c ? thenS : elseS);
        return Optional.empty();
    }

    @Override
    public String toString() {
        return "(if " + cond
                + " then " + thenS
                + " else " + elseS + ")";
    }
}