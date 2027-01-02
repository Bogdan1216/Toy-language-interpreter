package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.type.BoolType;

/**
 * Evaluates a relational expression between two integer operands.
 * Returns a BoolValue containing the result of the comparison.
 * Throws ExpressionException if an operand is not an integer.
 */
public record RelationalExp(
        RelOp op, IExp left, IExp right
) implements IExp {

    @Override
    public IValue eval(
            IDictionary<String, IValue> symTable,
            IHeap heap) throws MyException {

        if (!(left.eval(symTable, heap) instanceof IntValue(int n1)))
            throw new ExpressionException(
                    "first operand is not an integer");

        if (!(right.eval(symTable, heap) instanceof IntValue(int n2)))
            throw new ExpressionException(
                    "second operand is not an integer");

        return new BoolValue(switch (op) {
            case LT -> n1 < n2;
            case LE -> n1 <= n2;
            case EQ -> n1 == n2;
            case NE -> n1 != n2;
            case GT -> n1 > n2;
            case GE -> n1 >= n2;
        });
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

        if (!leftType.equals(new IntType()))
            throw new TypeCheckException(
                    "first operand of " + this
                            + " is not an integer");

        if (!rightType.equals(new IntType()))
            throw new TypeCheckException(
                    "second operand of " + this
                            + " is not an integer");

        return new BoolType();
    }

}