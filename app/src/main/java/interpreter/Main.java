
package interpreter;

import interpreter.controller.Controller;
import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.stmt.IStmt;
import interpreter.repository.Repository;
import interpreter.view.*;

import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        List<IStmt> programs =
                new ArrayList<>(Examples.ALL);

        programs.addAll(Examples.INVALID);

        TextMenu menu = new TextMenu();
        menu.addCommand(new ExitCommand("0", "exit"));

        for (int i = 0; i < programs.size(); i++) {
            IStmt program = programs.get(i);

            try {
                // Check types before creating a PrgState.
                program.typecheck(new MyDictionary<>());

            } catch (MyException e) {
                System.out.println(
                        "Example " + (i + 1)
                                + " rejected by the type checker: "
                                + e.getMessage());

                continue;
            }

            var repository = new Repository(
                    PrgState.of(program),
                    "log" + (i + 1) + ".txt");

            var controller =
                    new Controller(repository, true);

            menu.addCommand(new RunExampleCommand(
                    String.valueOf(i + 1),
                    program.toString(),
                    controller));
        }

        menu.show();
    }
}
