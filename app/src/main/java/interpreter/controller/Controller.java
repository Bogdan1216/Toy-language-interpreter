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



    //elimina programe cu stiva goala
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


    // Executes one step for each active program state in parallel.
    // Collects child states created by fork and adds them
    // to the next execution round.
    void oneStepForAllPrg(List<PrgState> prgList)
            throws MyException, InterruptedException {

        // Log each program state before execution.
        for (PrgState state : prgList)
            repo.logPrgStateExec(state);

        // Create one task for each active program state.
        List<Callable<Optional<PrgState>>> tasks =
                prgList.stream()
                        .map(state ->
                                (Callable<Optional<PrgState>>)
                                        state::oneStep)
                        .toList();
        // Execute all tasks and wait for the round to finish.
        List<Future<Optional<PrgState>>> futures =
                executor.invokeAll(tasks);

        // Store children created by fork.
        List<PrgState> children = new ArrayList<>();


        // Retrieve the result of each task.
        for (Future<Optional<PrgState>> future : futures) {
            try {
                // Add the child if the task created one.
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
        // Update the repository with all program states.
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


    // Runs all program states until their execution stacks are empty.
   // Performs garbage collection between execution rounds
   // and shuts down the executor when execution finishes.
    public void allStep()
            throws MyException, InterruptedException {

        executor = Executors.newFixedThreadPool(2);

        try {
            List<PrgState> programs = removeCompletedPrg(repo.getPrgList());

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
