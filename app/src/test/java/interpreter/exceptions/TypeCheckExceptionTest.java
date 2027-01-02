
package interpreter;

import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.exp.*;
import interpreter.model.stmt.*;
import interpreter.model.type.*;
import interpreter.model.value.*;
import interpreter.view.Examples;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TypeCheckerTest {

    private static IDictionary<String, IType> emptyEnv() {
        return new MyDictionary<>();
    }

    private static IExp number(int value) {
        return new ValueExp(new IntValue(value));
    }

    private static IExp bool(boolean value) {
        return new ValueExp(new BoolValue(value));
    }

    private static IExp string(String value) {
        return new ValueExp(new StringValue(value));
    }

    private static void rejects(IExp expression) {
        assertThrows(
                TypeCheckException.class,
                () -> expression.typecheck(emptyEnv()));
    }

    private static void rejects(IStmt statement) {
        assertThrows(
                TypeCheckException.class,
                () -> statement.typecheck(emptyEnv()));
    }

    // Existing programs must remain valid.
    @Test
    void allExistingExamplesAreWellTyped()
            throws Exception {

        assertEquals(11, Examples.ALL.size());

        for (IStmt program : Examples.ALL)
            program.typecheck(emptyEnv());
    }

    @Test
    void invalidExamplesAreRejected() {
        assertTrue(Examples.INVALID.size() >= 2);

        for (IStmt program : Examples.INVALID)
            rejects(program);
    }

    // Expression type checking

    @Test
    void valuesHaveTheirOwnTypes()
            throws Exception {

        assertEquals(
                new IntType(),
                number(10).typecheck(emptyEnv()));

        assertEquals(
                new BoolType(),
                bool(true).typecheck(emptyEnv()));

        assertEquals(
                new StringType(),
                string("file.txt").typecheck(emptyEnv()));

        assertEquals(
                new RefType(new IntType()),
                new ValueExp(
                        new RefValue(0, new IntType()))
                        .typecheck(emptyEnv()));
    }

    @Test
    void variableUsesDeclaredType()
            throws Exception {

        var env = emptyEnv();
        env.put("v", new IntType());

        assertEquals(
                new IntType(),
                new VarExp("v").typecheck(env));
    }

    @Test
    void undeclaredVariableIsRejected() {
        rejects(new VarExp("missing"));
    }

    @Test
    void arithmeticReturnsInt() throws Exception {
        for (ArithOp op : ArithOp.values()) {
            IExp expression = new ArithExp(
                    op, number(10), number(2));

            assertEquals(
                    new IntType(),
                    expression.typecheck(emptyEnv()));
        }
    }

    @Test
    void arithmeticRejectsWrongLeftOperand() {
        rejects(new ArithExp(
                ArithOp.ADD,
                bool(true),
                number(1)));
    }

    @Test
    void arithmeticRejectsWrongRightOperand() {
        rejects(new ArithExp(
                ArithOp.SUB,
                number(1),
                bool(false)));
    }

    @Test
    void logicReturnsBool() throws Exception {
        for (LogicOp op : LogicOp.values()) {
            IExp expression = new LogicExp(
                    op, bool(true), bool(false));

            assertEquals(
                    new BoolType(),
                    expression.typecheck(emptyEnv()));
        }
    }

    @Test
    void logicRejectsWrongLeftOperand() {
        rejects(new LogicExp(
                LogicOp.AND,
                number(1),
                bool(true)));
    }

    @Test
    void logicRejectsWrongRightOperand() {
        rejects(new LogicExp(
                LogicOp.OR,
                bool(true),
                number(1)));
    }

    @Test
    void relationalReturnsBool() throws Exception {
        for (RelOp op : RelOp.values()) {
            IExp expression = new RelationalExp(
                    op, number(1), number(2));

            assertEquals(
                    new BoolType(),
                    expression.typecheck(emptyEnv()));
        }
    }

    @Test
    void relationalRejectsWrongLeftOperand() {
        rejects(new RelationalExp(
                RelOp.LT,
                bool(true),
                number(1)));
    }

    @Test
    void relationalRejectsWrongRightOperand() {
        rejects(new RelationalExp(
                RelOp.EQ,
                number(1),
                bool(true)));
    }

    @Test
    void readHeapReturnsInnerType()
            throws Exception {

        var env = emptyEnv();
        env.put("a", new RefType(new IntType()));

        assertEquals(
                new IntType(),
                new ReadHeapExp(new VarExp("a"))
                        .typecheck(env));
    }

    @Test
    void nestedHeapReadsHaveCorrectTypes()
            throws Exception {

        var env = emptyEnv();

        env.put(
                "a",
                new RefType(
                        new RefType(new IntType())));

        IExp firstRead =
                new ReadHeapExp(new VarExp("a"));

        IExp secondRead =
                new ReadHeapExp(firstRead);

        assertEquals(
                new RefType(new IntType()),
                firstRead.typecheck(env));

        assertEquals(
                new IntType(),
                secondRead.typecheck(env));
    }

    @Test
    void readingHeapFromNonReferenceIsRejected() {
        rejects(new ReadHeapExp(number(10)));
    }

    @Test
    void typeCheckingDoesNotEvaluateExpressions()
            throws Exception {

        IExp divisionByZero = new ArithExp(
                ArithOp.DIV,
                number(10),
                number(0));

        assertEquals(
                new IntType(),
                divisionByZero.typecheck(emptyEnv()));
    }

    // Simple statements

    @Test
    void declarationAddsVariable()
            throws Exception {

        var env = emptyEnv();

        new VarDeclStmt("v", new IntType())
                .typecheck(env);

        assertEquals(
                new IntType(),
                env.lookup("v"));
    }

    @Test
    void duplicateDeclarationIsRejected() {
        rejects(new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new VarDeclStmt("v", new IntType())));
    }

    @Test
    void validAssignmentIsAccepted()
            throws Exception {

        IStmt program = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new AssignStmt("v", number(10)));

        program.typecheck(emptyEnv());
    }

    @Test
    void assignmentWithWrongTypeIsRejected() {
        rejects(new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new AssignStmt("v", bool(true))));
    }

    @Test
    void assignmentToUndeclaredVariableIsRejected() {
        rejects(new AssignStmt("v", number(10)));
    }

    @Test
    void compoundStatementPassesEnvironment()
            throws Exception {

        var env = emptyEnv();

        IStmt program = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new AssignStmt("v", number(10)));

        var result = program.typecheck(env);

        assertEquals(
                new IntType(),
                result.lookup("v"));
    }

    @Test
    void printAcceptsAnyValidExpression()
            throws Exception {

        var env = emptyEnv();

        new PrintStmt(number(10)).typecheck(env);
        new PrintStmt(bool(true)).typecheck(env);
        new PrintStmt(string("hello")).typecheck(env);
    }

    @Test
    void printRejectsInvalidExpression() {
        rejects(new PrintStmt(new VarExp("missing")));
    }

    @Test
    void nopKeepsTheSameEnvironment()
            throws Exception {

        var env = emptyEnv();

        assertSame(
                env,
                new NopStmt().typecheck(env));
    }

    // If, while and fork

    @Test
    void validIfIsAccepted() throws Exception {
        IStmt statement = new IfStmt(
                bool(true),
                new PrintStmt(number(1)),
                new PrintStmt(number(2)));

        statement.typecheck(emptyEnv());
    }

    @Test
    void ifRequiresBooleanCondition() {
        rejects(new IfStmt(
                number(1),
                new NopStmt(),
                new NopStmt()));
    }

    @Test
    void ifChecksBothBranches() {
        rejects(new IfStmt(
                bool(true),
                new NopStmt(),
                new PrintStmt(
                        new ArithExp(
                                ArithOp.ADD,
                                bool(true),
                                number(1)))));
    }

    @Test
    void ifDeclarationsDoNotEscape() {
        IStmt program = new CompStmt(
                new IfStmt(
                        bool(true),
                        new VarDeclStmt("x", new IntType()),
                        new VarDeclStmt("x", new IntType())),
                new PrintStmt(new VarExp("x")));

        rejects(program);
    }

    @Test
    void validWhileIsAccepted()
            throws Exception {

        IStmt statement = new WhileStmt(
                bool(true),
                new NopStmt());

        statement.typecheck(emptyEnv());
    }

    @Test
    void whileRequiresBooleanCondition() {
        rejects(new WhileStmt(
                number(1),
                new NopStmt()));
    }

    @Test
    void whileChecksItsBody() {
        rejects(new WhileStmt(
                bool(true),
                new PrintStmt(new VarExp("missing"))));
    }

    @Test
    void whileDeclarationsDoNotEscape() {
        IStmt program = new CompStmt(
                new WhileStmt(
                        bool(true),
                        new VarDeclStmt("x", new IntType())),
                new PrintStmt(new VarExp("x")));

        rejects(program);
    }

    @Test
    void validForkIsAccepted()
            throws Exception {

        IStmt statement = new ForkStmt(
                new VarDeclStmt("x", new IntType()));

        statement.typecheck(emptyEnv());
    }

    @Test
    void forkChecksChildStatement() {
        rejects(new ForkStmt(
                new PrintStmt(new VarExp("missing"))));
    }

    @Test
    void forkDeclarationsDoNotEscape() {
        IStmt program = new CompStmt(
                new ForkStmt(
                        new VarDeclStmt("x", new IntType())),
                new PrintStmt(new VarExp("x")));

        rejects(program);
    }

    // Heap operations

    @Test
    void validNewIsAccepted()
            throws Exception {

        IStmt program = new CompStmt(
                new VarDeclStmt(
                        "a", new RefType(new IntType())),
                new NewStmt("a", number(10)));

        program.typecheck(emptyEnv());
    }

    @Test
    void newRejectsWrongValueType() {
        rejects(new CompStmt(
                new VarDeclStmt(
                        "a", new RefType(new IntType())),
                new NewStmt("a", bool(true))));
    }

    @Test
    void newRequiresReferenceVariable() {
        rejects(new CompStmt(
                new VarDeclStmt("a", new IntType()),
                new NewStmt("a", number(10))));
    }

    @Test
    void newRequiresDeclaredVariable() {
        rejects(new NewStmt("a", number(10)));
    }

    @Test
    void validHeapWriteIsAccepted()
            throws Exception {

        IStmt program = new CompStmt(
                new VarDeclStmt(
                        "a", new RefType(new IntType())),
                new WriteHeapStmt("a", number(30)));

        program.typecheck(emptyEnv());
    }

    @Test
    void heapWriteRejectsWrongValueType() {
        rejects(new CompStmt(
                new VarDeclStmt(
                        "a", new RefType(new IntType())),
                new WriteHeapStmt("a", bool(true))));
    }

    @Test
    void heapWriteRequiresReferenceVariable() {
        rejects(new CompStmt(
                new VarDeclStmt("a", new IntType()),
                new WriteHeapStmt("a", number(10))));
    }

    @Test
    void heapWriteRequiresDeclaredVariable() {
        rejects(new WriteHeapStmt("a", number(10)));
    }

    @Test
    void nestedReferenceAllocationIsAccepted()
            throws Exception {

        IStmt program = new CompStmt(
                new VarDeclStmt(
                        "a", new RefType(new IntType())),
                new CompStmt(
                        new VarDeclStmt(
                                "b",
                                new RefType(
                                        new RefType(
                                                new IntType()))),
                        new NewStmt(
                                "b", new VarExp("a"))));

        program.typecheck(emptyEnv());
    }

    // File operations

    @Test
    void validFileOperationsAreAccepted()
            throws Exception {

        var env = emptyEnv();
        env.put("v", new IntType());

        new OpenRFileStmt(string("test.in"))
                .typecheck(env);

        new ReadFileStmt(string("test.in"), "v")
                .typecheck(env);

        new CloseRFileStmt(string("test.in"))
                .typecheck(env);
    }

    @Test
    void openFileRequiresString() {
        rejects(new OpenRFileStmt(number(10)));
    }

    @Test
    void closeFileRequiresString() {
        rejects(new CloseRFileStmt(bool(true)));
    }

    @Test
    void readFileRequiresStringFilename() {
        var env = emptyEnv();
        env.put("v", new IntType());

        assertThrows(
                TypeCheckException.class,
                () -> new ReadFileStmt(number(10), "v")
                        .typecheck(env));
    }

    @Test
    void readFileRequiresIntegerVariable() {
        var env = emptyEnv();
        env.put("v", new BoolType());

        assertThrows(
                TypeCheckException.class,
                () -> new ReadFileStmt(
                        string("test.in"), "v")
                        .typecheck(env));
    }

    @Test
    void readFileRequiresDeclaredVariable() {
        rejects(new ReadFileStmt(
                string("test.in"), "missing"));
    }
}
