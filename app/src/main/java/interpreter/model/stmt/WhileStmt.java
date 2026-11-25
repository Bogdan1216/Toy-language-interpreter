package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.BoolValue;

/**
 * Repeats a statement while a boolean condition is true.
 * Uses the execution stack instead of a Java while loop.
 */
public record WhileStmt(
        IExp cond, IStmt body
) implements IStmt {

    @Override
    public PrgState execute(PrgState state) throws MyException {

        if (!(cond.eval(
                state.getSymTable(),
                state.getHeap()) instanceof BoolValue(boolean result)))
            throw new StatementException(
                    "while: condition " + cond + " is not a boolean");

        if (result) {
            state.getExeStack().push(this);
            state.getExeStack().push(body);
        }

        return state;
    }

    @Override
    public String toString() {
        return "(while (" + cond + ") " + body + ")";
    }
}