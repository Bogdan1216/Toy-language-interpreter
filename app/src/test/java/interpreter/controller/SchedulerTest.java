package interpreter.controller;

import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.stmt.*;
import interpreter.model.exp.ValueExp;
import interpreter.model.value.IntValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class SchedulerTest {

    @TempDir
    Path tempDir;

    @Test
    void removeCompletedKeepsMutableActiveList()
            throws Exception {

        PrgState finished = PrgState.of(new NopStmt());
        finished.oneStep();

        PrgState active = PrgState.of(new NopStmt());

        Controller controller = new Controller(
                new Repository(
                        active,
                        tempDir.resolve("filter.log").toString()),
                false);

        List<PrgState> result =
                controller.removeCompletedPrg(
                        List.of(finished, active));

        assertEquals(List.of(active), result);

        result.add(PrgState.of(new NopStmt()));
        assertEquals(2, result.size());
    }

    @Test
    void example11UsesCopiedSymbolsAndSharedHeap()
            throws Exception {

        PrgState main = PrgState.of(Examples.EX11);

        Repository repo = new Repository(
                main,
                tempDir.resolve("ex11.log").toString());

        new Controller(repo, false).allStep();

        PrgState child = repo.getPrgList().stream()
                .filter(p -> p.getId() != main.getId())
                .findFirst()
                .orElseThrow();

        assertEquals(
                new IntValue(10),
                main.getSymTable().lookup("v"));

        assertEquals(
                new IntValue(32),
                child.getSymTable().lookup("v"));

        assertSame(main.getHeap(), child.getHeap());

        assertEquals(
                new IntValue(30),
                main.getHeap().get(1));

        assertEquals(
                List.of(
                        new IntValue(10),
                        new IntValue(30),
                        new IntValue(32),
                        new IntValue(30)),
                main.getOut().toList());

        String log = Files.readString(
                tempDir.resolve("ex11.log"));

        assertTrue(log.contains("Id: " + main.getId()));
        assertTrue(log.contains("Id: " + child.getId()));
    }

    @Test
    void nestedForkCreatesThreeDistinctIdsInLog()
            throws Exception {

        PrgState main = PrgState.of(
                new ForkStmt(
                        new ForkStmt(new NopStmt())));

        Path logFile = tempDir.resolve("nested.log");

        Repository repo =
                new Repository(main, logFile.toString());

        new Controller(repo, false).allStep();

        Set<String> ids = Pattern
                .compile("(?m)^Id: (\\d+)$")
                .matcher(Files.readString(logFile))
                .results()
                .map(m -> m.group(1))
                .collect(Collectors.toSet());

        assertEquals(3, ids.size());
    }

    @Test
    void workerErrorsAreUnwrapped() {

        PrgState main = PrgState.of(
                new ForkStmt(
                        new AssignStmt(
                                "missing",
                                new ValueExp(
                                        new IntValue(1)))));

        Repository repo = new Repository(
                main,
                tempDir.resolve("error.log").toString());

        Controller controller =
                new Controller(repo, false);

        assertThrows(
                StatementException.class,
                controller::allStep);
    }
}