package interpreter.model;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.adt.*;
import interpreter.model.stmt.IStmt;
import interpreter.model.value.IValue;
import interpreter.model.value.StringValue;

import java.io.BufferedReader;
import java.util.Optional;
import java.util.TreeMap;

public class PrgState {

    private static int nextId = 1;
    private final int id;

    private IStack<IStmt> exeStack;
    private IDictionary<String, IValue> symTable;
    private IList<IValue> out;
    private IDictionary<StringValue, BufferedReader> fileTable;
    private IHeap heap;

    private final IStmt originalProgram;

    // Generates a unique ID for each program state.
    private static synchronized int newId() {
        return nextId++;
    }

    public PrgState(
            IStack<IStmt> exeStack,
            IDictionary<String, IValue> symTable,
            IList<IValue> out,
            IDictionary<StringValue, BufferedReader> fileTable,
            IHeap heap,
            IStmt program) {

        this.id = newId();
        this.exeStack = exeStack;
        this.symTable = symTable;
        this.out = out;
        this.fileTable = fileTable;
        this.heap = heap;
        this.originalProgram = program;

        exeStack.push(program);
    }

    public static PrgState of(IStmt program) {
        return new PrgState(
                new MyStack<>(),
                new MyDictionary<>(),
                new MyList<>(),
                new MyDictionary<>(),
                new MyHeap(),
                program
        );
    }

    public int getId() {
        return id;
    }

    // Checks if the program state still has statements to execute.
    public boolean isNotCompleted() {
        return !exeStack.isEmpty();
    }


    // Executes the next statement from the execution stack.
   // Returns a child state if fork is executed, or Optional.empty()
   // for regular statements. Throws an exception if the stack is empty.
    public Optional<PrgState> oneStep() throws MyException {
        if (exeStack.isEmpty())
            throw new StatementException(
                    "program state stack is empty");

        IStmt currentStatement = exeStack.pop();
        return currentStatement.execute(this);
    }

    public IStack<IStmt> getExeStack() {
        return exeStack;
    }

    public IDictionary<String, IValue> getSymTable() {
        return symTable;
    }

    public IList<IValue> getOut() {
        return out;
    }

    public IDictionary<StringValue, BufferedReader> getFileTable() {
        return fileTable;
    }

    public IHeap getHeap() {
        return heap;
    }

    public IStmt getOriginalProgram() {
        return originalProgram;
    }

    public void setExeStack(IStack<IStmt> exeStack) {
        this.exeStack = exeStack;
    }

    public void setSymTable(
            IDictionary<String, IValue> symTable) {
        this.symTable = symTable;
    }

    public void setOut(IList<IValue> out) {
        this.out = out;
    }

    public void setFileTable(
            IDictionary<StringValue, BufferedReader> fileTable) {
        this.fileTable = fileTable;
    }

    public void setHeap(IHeap heap) {
        this.heap = heap;
    }

    public String toLogString() {
        var sb = new StringBuilder();

        sb.append("Id: ").append(id).append('\n');

        sb.append("ExeStack:\n");
        exeStack.toList().forEach(stmt ->
                sb.append(stmt).append('\n'));

        sb.append("SymTable:\n");
        symTable.toMap().forEach((key, value) ->
                sb.append(key)
                        .append(" --> ")
                        .append(value)
                        .append('\n'));

        sb.append("Out:\n");
        out.toList().forEach(value ->
                sb.append(value).append('\n'));

        sb.append("FileTable:\n");
        fileTable.toMap().keySet().forEach(file ->
                sb.append(file.val()).append('\n'));

        // Sort heap addresses for consistent logs.
        sb.append("Heap:\n");
        new TreeMap<>(heap.getContent())
                .forEach((address, value) ->
                        sb.append(address)
                                .append(" --> ")
                                .append(value)
                                .append('\n'));

        return sb.toString();
    }

    @Override
    public String toString() {
        return "Id: " + id + "\n"
                + "ExeStack: " + exeStack + "\n"
                + "SymTable: " + symTable + "\n"
                + "Out: " + out + "\n"
                + "FileTable: "
                + fileTable.toMap().keySet() + "\n"
                + "Heap: " + heap + "\n";
    }
}