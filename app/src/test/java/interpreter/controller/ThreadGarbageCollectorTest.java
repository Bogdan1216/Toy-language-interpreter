package interpreter.controller;

import interpreter.model.PrgState;
import interpreter.model.exp.ReadHeapExp;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.stmt.*;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.repository.Repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ThreadGarbageCollectorTest {

    @TempDir
    Path tempDir;

    @Test
    void childReferenceKeepsHeapLocationAlive()
            throws Exception {

        IStmt child = new CompStmt(
                new NopStmt(),
                new CompStmt(
                        new NopStmt(),
                        new PrintStmt(
                                new ReadHeapExp(
                                        new VarExp("a")))));

        IStmt program = new CompStmt(
                new VarDeclStmt(
                        "a",
                        new RefType(new IntType())),
                new CompStmt(
                        new NewStmt(
                                "a",
                                new ValueExp(new IntValue(50))),
                        new CompStmt(
                                new ForkStmt(child),
                                new CompStmt(
                                        new AssignStmt(
                                                "a",
                                                new ValueExp(
                                                        new RefValue(
                                                                0,
                                                                new IntType()))),
                                        new CompStmt(
                                                new NopStmt(),
                                                new NopStmt())))));

        PrgState main = PrgState.of(program);

        Repository repo = new Repository(
                main,
                tempDir.resolve("gc.log").toString());

        new Controller(repo, false).allStep();

        assertEquals(
                new RefValue(0, new IntType()),
                main.getSymTable().lookup("a"));

        assertEquals(
                new IntValue(50),
                main.getHeap().get(1));

        assertEquals(
                List.of(new IntValue(50)),
                main.getOut().toList());
    }
}