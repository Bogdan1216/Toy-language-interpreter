package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.repository.IRepository;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

public class Controller {

    private final IRepository repo;
    private final boolean displayFlag;

    private ExecutorService executor;

    public Controller(IRepository repo, boolean displayFlag) {
        this.repo = repo;
        this.displayFlag = displayFlag;
    }

    List<PrgState> removeCompletedPrg(
            List<PrgState> prgList) {

        return prgList.stream()
                .filter(PrgState::isNotCompleted)
                .collect(Collectors.toList());
    }

    private void collectGarbage(List<PrgState> prgList) {

        Set<Integer> roots =
                GarbageCollector.getAddrFromSymTable(
                        prgList.stream()
                                .flatMap(state ->
                                        state.getSymTable()
                                                .toMap()
                                                .values()
                                                .stream())
                                .toList());

        var heap = prgList.getFirst().getHeap();

        heap.setContent(
                GarbageCollector.safeGarbageCollector(
                        roots,
                        heap.getContent()));
    }

    void oneStepForAllPrg(List<PrgState> prgList)
            throws MyException, InterruptedException {

        for (PrgState state : prgList)
            repo.logPrgStateExec(state);

        List<Callable<Optional<PrgState>>> tasks =
                prgList.stream()
                        .map(state ->
                                (Callable<Optional<PrgState>>)
                                        state::oneStep)
                        .toList();

        List<Future<Optional<PrgState>>> futures =
                executor.invokeAll(tasks);

        List<PrgState> children = new ArrayList<>();

        for (Future<Optional<PrgState>> future : futures) {
            try {
                future.get().ifPresent(children::add);

            } catch (ExecutionException e) {
                if (e.getCause()
                        instanceof MyException error)
                    throw error;

                throw new MyException(
                        "unexpected execution error",
                        e.getCause());
            }
        }

        // Children join the next round.
        prgList.addAll(children);
        repo.setPrgList(prgList);

        for (PrgState state : prgList) {
            repo.logPrgStateExec(state);

            if (displayFlag)
                System.out.println(state);
        }
    }

    private void closeOpenFiles(Exception originalError) {

        List<PrgState> programs = repo.getPrgList();

        if (programs.isEmpty())
            return;

        var fileTable = programs.getFirst().getFileTable();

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

    public void allStep()
            throws MyException, InterruptedException {

        executor = Executors.newFixedThreadPool(2);

        try {
            List<PrgState> programs =
                    removeCompletedPrg(repo.getPrgList());

            while (!programs.isEmpty()) {
                collectGarbage(programs);
                oneStepForAllPrg(programs);

                programs =
                        removeCompletedPrg(repo.getPrgList());
            }

        } catch (MyException | InterruptedException e) {
            // Wait for workers before closing files they may still be using.
            executor.shutdownNow();
            executor.close();
            closeOpenFiles(e);
            throw e;

        } finally {
            executor.shutdownNow();
        }
    }
}
