package interpreter.view;

import interpreter.model.type.RefType;
import interpreter.model.exp.*;
import interpreter.model.stmt.*;
import interpreter.model.type.BoolType;
import interpreter.model.type.IntType;
import interpreter.model.type.StringType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;

import java.util.List;

public final class Examples {
    private Examples() { }

    // Ex1: int v; v = 2; print(v)
    public static final IStmt EX1 = new CompStmt(
            new VarDeclStmt("v", new IntType()),
            new CompStmt(
                    new AssignStmt("v",
                            new ValueExp(new IntValue(2))),
                    new PrintStmt(new VarExp("v"))));

    // Ex2: int a; int b; a = 2 + 3 * 5; b = a + 1; print(b)
    public static final IStmt EX2 = new CompStmt(
            new VarDeclStmt("a", new IntType()),
            new CompStmt(
                    new VarDeclStmt("b", new IntType()),
                    new CompStmt(
                            new AssignStmt("a",
                                    new ArithExp(ArithOp.ADD,
                                            new ValueExp(new IntValue(2)),
                                            new ArithExp(ArithOp.MUL,
                                                    new ValueExp(new IntValue(3)),
                                                    new ValueExp(new IntValue(5))))),
                            new CompStmt(
                                    new AssignStmt("b",
                                            new ArithExp(ArithOp.ADD,
                                                    new VarExp("a"),
                                                    new ValueExp(new IntValue(1)))),
                                    new PrintStmt(new VarExp("b"))))));

    // Ex3: bool a; int v; a = true; if a then v = 2 else v = 3; print(v)
    public static final IStmt EX3 = new CompStmt(
            new VarDeclStmt("a", new BoolType()),
            new CompStmt(
                    new VarDeclStmt("v", new IntType()),
                    new CompStmt(
                            new AssignStmt("a",
                                    new ValueExp(new BoolValue(true))),
                            new CompStmt(
                                    new IfStmt(
                                            new VarExp("a"),
                                            new AssignStmt("v",
                                                    new ValueExp(new IntValue(2))),
                                            new AssignStmt("v",
                                                    new ValueExp(new IntValue(3)))),
                                    new PrintStmt(new VarExp("v"))))));

    // Ex4: file operations
    public static IStmt fileExample(String fileName) {
        return new CompStmt(
                new VarDeclStmt("varf", new StringType()),
                new CompStmt(
                        new AssignStmt("varf",
                                new ValueExp(new StringValue(fileName))),
                        new CompStmt(
                                new OpenRFileStmt(new VarExp("varf")),
                                new CompStmt(
                                        new VarDeclStmt("varc", new IntType()),
                                        new CompStmt(
                                                new ReadFileStmt(new VarExp("varf"), "varc"),
                                                new CompStmt(
                                                        new PrintStmt(new VarExp("varc")),
                                                        new CompStmt(
                                                                new ReadFileStmt(new VarExp("varf"), "varc"),
                                                                new CompStmt(
                                                                        new PrintStmt(new VarExp("varc")),
                                                                        new CloseRFileStmt(new VarExp("varf"))
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
                )
        );
    }

    public static final IStmt EX4 = fileExample("test.in");

    // Ex5: int a; int b; a = 5; b = 7; if a < b then print(a) else print(b)
    public static final IStmt EX5 = new CompStmt(
            new VarDeclStmt("a", new IntType()),
            new CompStmt(
                    new VarDeclStmt("b", new IntType()),
                    new CompStmt(
                            new AssignStmt("a",
                                    new ValueExp(new IntValue(5))),
                            new CompStmt(
                                    new AssignStmt("b",
                                            new ValueExp(new IntValue(7))),
                                    new IfStmt(
                                            new RelationalExp(
                                                    RelOp.LT,
                                                    new VarExp("a"),
                                                    new VarExp("b")),
                                            new PrintStmt(new VarExp("a")),
                                            new PrintStmt(new VarExp("b")))))));

    // Ex6: reference allocation
    // Ref int v; new(v, 20); Ref Ref int a; new(a, v);
    // print(v); print(a)
    public static final IStmt EX6 = new CompStmt(
            new VarDeclStmt("v", new RefType(new IntType())),
            new CompStmt(
                    new NewStmt("v",
                            new ValueExp(new IntValue(20))),
                    new CompStmt(
                            new VarDeclStmt("a",
                                    new RefType(
                                            new RefType(new IntType()))),
                            new CompStmt(
                                    new NewStmt("a", new VarExp("v")),
                                    new CompStmt(
                                            new PrintStmt(new VarExp("v")),
                                            new PrintStmt(new VarExp("a")))))));

    // Ex7: heap reading
    // print(rH(v)); print(rH(rH(a)) + 5)
    public static final IStmt EX7 = new CompStmt(
            new VarDeclStmt("v", new RefType(new IntType())),
            new CompStmt(
                    new NewStmt("v",
                            new ValueExp(new IntValue(20))),
                    new CompStmt(
                            new VarDeclStmt("a",
                                    new RefType(
                                            new RefType(new IntType()))),
                            new CompStmt(
                                    new NewStmt("a", new VarExp("v")),
                                    new CompStmt(
                                            new PrintStmt(
                                                    new ReadHeapExp(
                                                            new VarExp("v"))),
                                            new PrintStmt(
                                                    new ArithExp(
                                                            ArithOp.ADD,
                                                            new ReadHeapExp(
                                                                    new ReadHeapExp(
                                                                            new VarExp("a"))),
                                                            new ValueExp(
                                                                    new IntValue(5)))))))));

    // Ex8: heap writing
    // Ref int v; new(v, 20); print(rH(v)); wH(v, 30);
    // print(rH(v) + 5)
    public static final IStmt EX8 = new CompStmt(
            new VarDeclStmt("v", new RefType(new IntType())),
            new CompStmt(
                    new NewStmt("v",
                            new ValueExp(new IntValue(20))),
                    new CompStmt(
                            new PrintStmt(
                                    new ReadHeapExp(new VarExp("v"))),
                            new CompStmt(
                                    new WriteHeapStmt("v",
                                            new ValueExp(new IntValue(30))),
                                    new PrintStmt(
                                            new ArithExp(
                                                    ArithOp.ADD,
                                                    new ReadHeapExp(
                                                            new VarExp("v")),
                                                    new ValueExp(
                                                            new IntValue(5))))))));

    // Ex9: safe garbage collection with indirect references
    // Ref int v; new(v, 20); Ref Ref int a;
    // new(a, v); new(v, 30); print(rH(rH(a)))
    public static final IStmt EX9 = new CompStmt(
            new VarDeclStmt("v", new RefType(new IntType())),
            new CompStmt(
                    new NewStmt("v",
                            new ValueExp(new IntValue(20))),
                    new CompStmt(
                            new VarDeclStmt("a",
                                    new RefType(
                                            new RefType(new IntType()))),
                            new CompStmt(
                                    new NewStmt("a", new VarExp("v")),
                                    new CompStmt(
                                            new NewStmt("v",
                                                    new ValueExp(
                                                            new IntValue(30))),
                                            new PrintStmt(
                                                    new ReadHeapExp(
                                                            new ReadHeapExp(
                                                                    new VarExp("a")))))))));

    // Ex10: while loop
    // int v; v = 4;
    // while (v > 0) { print(v); v = v - 1; }
    // print(v)
    public static final IStmt EX10 = new CompStmt(
            new VarDeclStmt("v", new IntType()),
            new CompStmt(
                    new AssignStmt("v",
                            new ValueExp(new IntValue(4))),
                    new CompStmt(
                            new WhileStmt(
                                    new RelationalExp(
                                            RelOp.GT,
                                            new VarExp("v"),
                                            new ValueExp(new IntValue(0))),
                                    new CompStmt(
                                            new PrintStmt(new VarExp("v")),
                                            new AssignStmt("v",
                                                    new ArithExp(
                                                            ArithOp.SUB,
                                                            new VarExp("v"),
                                                            new ValueExp(
                                                                    new IntValue(1)))))),
                            new PrintStmt(new VarExp("v")))));

    // Builds a right-associated compound statement.
    private static IStmt sequence(IStmt... statements) {
        if (statements.length == 0)
            throw new IllegalArgumentException(
                    "empty statement sequence");

        IStmt result = statements[statements.length - 1];

        for (int i = statements.length - 2; i >= 0; i--)
            result = new CompStmt(statements[i], result);

        return result;
    }


    // Ex11: separate symbol tables, shared heap.
    public static final IStmt EX11 = sequence(
            new VarDeclStmt("v", new IntType()),
            new VarDeclStmt(
                    "a", new RefType(new IntType())),

            new AssignStmt(
                    "v",
                    new ValueExp(new IntValue(10))),

            new NewStmt(
                    "a",
                    new ValueExp(new IntValue(22))),

            new ForkStmt(sequence(
                    new WriteHeapStmt(
                            "a",
                            new ValueExp(new IntValue(30))),

                    new AssignStmt(
                            "v",
                            new ValueExp(new IntValue(32))),

                    new PrintStmt(new VarExp("v")),

                    new PrintStmt(
                            new ReadHeapExp(new VarExp("a")))
            )),

            new PrintStmt(new VarExp("v")),

            new PrintStmt(
                    new ReadHeapExp(new VarExp("a")))
    );




    // Invalid: assigning a boolean to an integer variable.
    public static final IStmt INVALID_ASSIGNMENT = sequence(
            new VarDeclStmt("v", new IntType()),
            new AssignStmt(
                    "v",
                    new ValueExp(new BoolValue(true)))
    );

    // Invalid: the else branch contains true + 1.
    public static final IStmt INVALID_BRANCH = sequence(
            new VarDeclStmt("v", new IntType()),
            new IfStmt(
                    new RelationalExp(
                            RelOp.LT,
                            new VarExp("v"),
                            new ValueExp(new IntValue(1))),
                    new PrintStmt(new VarExp("v")),
                    new PrintStmt(
                            new ArithExp(
                                    ArithOp.ADD,
                                    new ValueExp(
                                            new BoolValue(true)),
                                    new ValueExp(
                                            new IntValue(1)))))
    );


    public static final List<IStmt> ALL = List.of(
            EX1, EX2, EX3, EX4, EX5,
            EX6, EX7, EX8, EX9, EX10, EX11
    );

    public static final List<IStmt> INVALID = List.of(
            INVALID_ASSIGNMENT,
            INVALID_BRANCH
    );
}

