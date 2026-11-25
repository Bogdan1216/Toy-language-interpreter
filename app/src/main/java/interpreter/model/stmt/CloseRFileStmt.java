package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.StringValue;

import java.io.IOException;


/**
 * Closes an open file and removes its entry from the FileTable.
 * Throws StatementException if the file is not open
 * or if an I/O error occurs.
 */
public record CloseRFileStmt(IExp exp) implements IStmt {

    @Override
    public PrgState execute(PrgState state) throws MyException {
        if (!(exp.eval(state.getSymTable(), state.getHeap()) instanceof StringValue fileName))
            throw new StatementException(
                    "closeRFile: " + exp + " is not a string");

        var fileTable = state.getFileTable();

        if (!fileTable.isDefined(fileName))
            throw new StatementException(
                    "closeRFile: " + fileName + " is not open");

        try {
            fileTable.lookup(fileName).close();
            fileTable.remove(fileName);
        } catch (IOException e) {
            throw new StatementException(
                    "closeRFile: cannot close " + fileName
                            + ": " + e.getMessage(),e);
        }

        return state;
    }

    @Override
    public String toString() {
        return "closeRFile(" + exp + ")";
    }
}
