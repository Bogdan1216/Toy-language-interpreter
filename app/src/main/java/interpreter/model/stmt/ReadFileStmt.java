package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;

import java.io.IOException;
import java.util.Optional;

public record ReadFileStmt(IExp exp, String varName)
        implements IStmt {

    @Override
    public Optional<PrgState> execute(PrgState state)
            throws MyException {

        var symTable = state.getSymTable();

        if (!symTable.isDefined(varName))
            throw new StatementException(
                    "readFile: variable " + varName
                            + " is not declared");

        if (!symTable.lookup(varName).getType()
                .equals(new IntType()))
            throw new StatementException(
                    "readFile: variable " + varName
                            + " is not an integer");

        if (!(exp.eval(
                symTable, state.getHeap())
                instanceof StringValue fileName))
            throw new StatementException(
                    "readFile: " + exp + " is not a string");

        var fileTable = state.getFileTable();

        synchronized (fileTable) {
            if (!fileTable.isDefined(fileName))
                throw new StatementException(
                        "readFile: " + fileName + " is not open");

            try {
                String line = fileTable.lookup(fileName).readLine();

                int value = line == null
                        ? 0
                        : Integer.parseInt(line.strip());

                symTable.update(varName, new IntValue(value));

            } catch (IOException e) {
                throw new StatementException(
                        "readFile: cannot read " + fileName
                                + ": " + e.getMessage(), e);

            } catch (NumberFormatException e) {
                throw new StatementException(
                        "readFile: invalid integer in " + fileName
                                + ": " + e.getMessage(), e);
            }
        }

        return Optional.empty();
    }

    @Override
    public String toString() {
        return "readFile(" + exp + ", " + varName + ")";
    }
}