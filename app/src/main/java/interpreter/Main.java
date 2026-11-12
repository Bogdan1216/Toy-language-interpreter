package interpreter;

import interpreter.controller.Controller;
import interpreter.model.PrgState;
import interpreter.model.stmt.IStmt;
import interpreter.repository.Repository;
import interpreter.view.*;

import java.util.List;

public class Main {

    public static void main(String[] args) {
        List<IStmt> programs = Examples.ALL;
        TextMenu menu = new TextMenu();

        menu.addCommand(new ExitCommand("0", "exit"));

        for (int i = 0; i < programs.size(); i++) {
            IStmt program = programs.get(i);

            var repository = new Repository(
                    PrgState.of(program),
                    "log" + (i + 1) + ".txt");

            var controller = new Controller(repository, true);

            menu.addCommand(new RunExampleCommand(
                    String.valueOf(i + 1),
                    program.toString(),
                    controller));
        }

        menu.show();
    }
}
