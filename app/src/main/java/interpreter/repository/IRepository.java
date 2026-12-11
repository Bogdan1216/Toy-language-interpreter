package interpreter.repository;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;

import java.util.List;

public interface IRepository {

    List<PrgState> getPrgList();// Returns a copy of the list of program states.


    void setPrgList(List<PrgState> prgList);// Updates the list of program states.

    // Logs the execution state of a specific program.
    void logPrgStateExec(PrgState state)
            throws MyException;
}