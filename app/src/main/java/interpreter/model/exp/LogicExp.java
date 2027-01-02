package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.type.IType;
import interpreter.model.type.BoolType;

public record LogicExp(LogicOp op, IExp left, IExp right) implements IExp {

    @Override
    public IValue eval(
            IDictionary<String, IValue> symTable,
            IHeap heap) throws MyException {

        if (!(left.eval(symTable, heap) instanceof BoolValue(boolean b1)))
            throw new ExpressionException(
                    "first operand is not a boolean");

        if (!(right.eval(symTable, heap) instanceof BoolValue(boolean b2)))
            throw new ExpressionException(
                    "second operand is not a boolean");

        return switch (op) {
            case AND -> new BoolValue(b1 && b2);
            case OR -> new BoolValue(b1 || b2);
        };
    }


    @Override
    public String toString() {
        return "(" + left + " " + op + " " + right + ")";
    }


    @Override
    public IType typecheck(
            IDictionary<String, IType> typeEnv)
            throws MyException {

        IType leftType = left.typecheck(typeEnv);
        IType rightType = right.typecheck(typeEnv);

        if (!leftType.equals(new BoolType()))
            throw new TypeCheckException(
                    "first operand of " + this
                            + " is not a boolean");

        if (!rightType.equals(new BoolType()))
            throw new TypeCheckException(
                    "second operand of " + this
                            + " is not a boolean");

        return new BoolType();
    }

}