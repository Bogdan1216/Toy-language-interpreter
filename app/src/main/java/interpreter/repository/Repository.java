package interpreter.repository;

import interpreter.exceptions.MyException;
import interpreter.exceptions.RepositoryException;
import interpreter.model.PrgState;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class Repository implements IRepository {

    private List<PrgState> states = new ArrayList<>();
    private final String logFilePath;

    public Repository(PrgState initial, String logFilePath) {
        states.add(initial);
        this.logFilePath = logFilePath;
    }

    @Override
    public List<PrgState> getPrgList() {
        return new ArrayList<>(states);
    }

    @Override
    public void setPrgList(List<PrgState> prgList) {
        states = new ArrayList<>(prgList);
    }

    @Override
    public void logPrgStateExec(PrgState state)
            throws MyException {

        try (var logFile = new PrintWriter(
                new BufferedWriter(
                        new FileWriter(logFilePath, true)))) {

            logFile.println(state.toLogString());

            if (logFile.checkError())
                throw new RepositoryException(
                        "cannot write the log file: "
                                + logFilePath);

        } catch (IOException e) {
            throw new RepositoryException(
                    "cannot write the log file "
                            + logFilePath, e);
        }
    }
}