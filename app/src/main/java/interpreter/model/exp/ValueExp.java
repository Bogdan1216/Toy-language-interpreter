package interpreter.model.exp;

import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.value.IValue;
import interpreter.model.type.IType;

public record ValueExp(IValue value) implements IExp {

    @Override
    public IValue eval(
            IDictionary<String, IValue> symTable,
            IHeap heap) {

        return value;
    }

    @Override
    public IType typecheck(
            IDictionary<String, IType> typeEnv) {

        return value.getType();
    }

    @Override
    public String toString() {
        return value.toString();
    }
}