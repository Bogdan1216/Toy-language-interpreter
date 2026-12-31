package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.type.IType;
import interpreter.model.type.RefType;

import java.util.Optional;

public record WriteHeapStmt(String varName, IExp exp)
        implements IStmt {

    @Override
    public Optional<PrgState> execute(PrgState state)
            throws MyException {

        var symTable = state.getSymTable();
        var heap = state.getHeap();

        if (!symTable.isDefined(varName))
            throw new StatementException(
                    "wH: " + varName + " is not declared");

        if (!(symTable.lookup(varName)
                instanceof RefValue ref))
            throw new StatementException(
                    "wH: " + varName + " is not a reference");

        if (!heap.isDefined(ref.address()))
            throw new StatementException(
                    "wH: address " + ref.address()
                            + " is not in the heap");

        IValue value = exp.eval(symTable, heap);

        if (!value.getType().equals(ref.locationType()))
            throw new StatementException(
                    "wH: " + exp
                            + " has type " + value.getType()
                            + ", expected " + ref.locationType());

        heap.update(ref.address(), value);
        return Optional.empty();
    }

    @Override
    public String toString() {
        return "wH(" + varName + ", " + exp + ")";
    }


    @Override
    public IDictionary<String, IType> typecheck(
            IDictionary<String, IType> typeEnv)
            throws MyException {

        if (!typeEnv.isDefined(varName))
            throw new TypeCheckException(
                    "wH: variable " + varName
                            + " is not declared");

        IType variableType = typeEnv.lookup(varName);
        IType expressionType = exp.typecheck(typeEnv);

        if (!variableType.equals(
                new RefType(expressionType)))
            throw new TypeCheckException(
                    "wH: variable has type "
                            + variableType
                            + ", expression has type "
                            + expressionType);

        return typeEnv;
    }

}