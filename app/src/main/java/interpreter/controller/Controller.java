package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.stmt.IStmt;
import interpreter.repository.IRepository;

import java.io.IOException;

public class Controller {

    private final IRepository repo;
    private final boolean displayFlag;

    public Controller(IRepository repo, boolean displayFlag) {
        this.repo = repo;
        this.displayFlag = displayFlag;
    }

    public PrgState oneStep(PrgState state) throws MyException {
        var stack = state.getExeStack();

        if (stack.isEmpty())
            throw new StatementException(
                    "execution stack is empty");

        IStmt crtStmt = stack.pop();
        return crtStmt.execute(state);
    }

    /**
     * Closes all files left open when program execution fails.
     * Preserves the original exception and attaches cleanup errors
     * as suppressed exceptions.
     */
    private void closeOpenFiles(
            PrgState state, MyException originalError) {

        var fileTable = state.getFileTable();

        for (var entry : fileTable.toMap().entrySet()) {
            try {
                entry.getValue().close();
            } catch (IOException e) {
                originalError.addSuppressed(e);
            } finally {
                try {
                    fileTable.remove(entry.getKey());
                } catch (MyException e) {
                    originalError.addSuppressed(e);
                }
            }
        }
    }

    public void allStep() throws MyException {
        PrgState prg = repo.getCrtPrg();

        try {
            // Log the initial program state.
            repo.logPrgStateExec();
            display(prg);

            while (!prg.getExeStack().isEmpty()) {
                oneStep(prg);

                // Log the state before garbage collection.
                repo.logPrgStateExec();

                // Keep all directly and indirectly reachable locations.
                prg.getHeap().setContent(
                        GarbageCollector.safeGarbageCollector(
                                GarbageCollector.getAddrFromSymTable(
                                        prg.getSymTable().toMap().values()),
                                prg.getHeap().getContent()));

                // Log the state after garbage collection.
                repo.logPrgStateExec();
                display(prg);
            }
        } catch (MyException e) {
            closeOpenFiles(prg, e);
            throw e;
        }
    }

    private void display(PrgState prg) {
        if (displayFlag)
            System.out.println(prg);
    }
}