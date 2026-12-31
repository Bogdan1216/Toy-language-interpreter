package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.BoolValue;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.type.IType;
import interpreter.model.type.BoolType;

import java.util.Optional;

public record WhileStmt(IExp cond, IStmt body)
        implements IStmt {

    @Override
    public Optional<PrgState> execute(PrgState state)
            throws MyException {

        if (!(cond.eval(
                state.getSymTable(),
                state.getHeap()) instanceof BoolValue(boolean result)))
            throw new StatementException(
                    "while: condition " + cond
                            + " is not a boolean");

        if (result) {
            state.getExeStack().push(this);
            state.getExeStack().push(body);
        }

        return Optional.empty();
    }

    @Override
    public String toString() {
        return "(while (" + cond + ") " + body + ")";
    }


    @Override
    public IDictionary<String, IType> typecheck(
            IDictionary<String, IType> typeEnv)
            throws MyException {

        if (!cond.typecheck(typeEnv)
                .equals(new BoolType()))
            throw new TypeCheckException(
                    "the condition of while is not a boolean");

        body.typecheck(typeEnv.copy());

        return typeEnv;
    }

}