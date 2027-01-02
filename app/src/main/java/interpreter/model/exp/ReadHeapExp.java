package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.type.IType;
import interpreter.model.type.RefType;

/**
 * Reads the value stored at the heap address
 * obtained by evaluating a reference expression.
 */
public record ReadHeapExp(IExp exp) implements IExp {

    @Override
    public IValue eval(IDictionary<String, IValue> symTable, IHeap heap) throws MyException {

        IValue value = exp.eval(symTable, heap);

        if (!(value instanceof RefValue ref))
            throw new ExpressionException(
                    "rH: " + exp + " is not a reference");

        if (!heap.isDefined(ref.address()))
            throw new ExpressionException(
                    "rH: address " + ref.address()
                            + " is not in the heap");

        return heap.get(ref.address());
    }

    @Override
    public String toString() {
        return "rH(" + exp + ")";
    }


    @Override
    public IType typecheck(
            IDictionary<String, IType> typeEnv)
            throws MyException {

        IType type = exp.typecheck(typeEnv);

        if (type instanceof RefType ref)
            return ref.inner();

        throw new TypeCheckException(
                "the argument of " + this
                        + " is not a reference");
    }

}