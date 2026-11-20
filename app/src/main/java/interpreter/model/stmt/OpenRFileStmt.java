package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.StringValue;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/**
 * Opens a file for reading.
 * Evaluates the file name expression, checks that it is a StringValue
 * and that the file is not already open, then stores a BufferedReader
 * in the FileTable. Throws StatementException on errors.
 */
public record OpenRFileStmt(IExp exp) implements IStmt {

    @Override
    public PrgState execute(PrgState state) throws MyException {
        if (!(exp.eval(state.getSymTable()) instanceof StringValue fileName))
            throw new StatementException(
                    "openRFile: " + exp + " is not a string");

        var fileTable = state.getFileTable();

        if (fileTable.isDefined(fileName))
            throw new StatementException(
                    "openRFile: " + fileName + " is already open");

        try {
            // The reader stays open until closeRFile.
            var reader = new BufferedReader(
                    new FileReader(fileName.val()));

            fileTable.put(fileName, reader);
        } catch (IOException e) {
            throw new StatementException(
                    "openRFile: cannot open " + fileName
                            + ": " + e.getMessage(),e);
        }

        return state;
    }

    @Override
    public String toString() {
        return "openRFile(" + exp + ")";
    }
}
