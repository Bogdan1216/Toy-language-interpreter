package interpreter.view;

import interpreter.controller.Controller;
import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyList;
import interpreter.model.adt.MyStack;
import interpreter.model.stmt.IStmt;
import interpreter.repository.Repository;
import java.util.Scanner;

public class TextMenu {
    private final Scanner in = new Scanner(System.in);
    private IStmt selected;

    public void run() {
        while (true) {
            printMenu();
            if (!in.hasNextLine())
                return;
            String choice = in.nextLine().strip();
            switch (choice) {
                case "0" -> { return; }
                case "1" -> selectProgram();
                case "2" -> runSelected();
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n=== Toy language interpreter ===");
        System.out.println("1. Select a program");
        System.out.println("2. Run the selected program");
        System.out.println("0. Exit");
        System.out.print("Option: ");
    }

    private void selectProgram() {
        for (int i = 0; i < Examples.ALL.size(); i++)
            System.out.println((i + 1) + ". " + Examples.ALL.get(i));
        System.out.print("Program number: ");
        if (!in.hasNextLine())
            return;
        try {
            int index = Integer.parseInt(in.nextLine().strip()) - 1;
            if (index < 0 || index >= Examples.ALL.size()) {
                System.out.println("There is no such program.");
                return;
            }
            selected = Examples.ALL.get(index);
            System.out.println("Selected: " + selected);
        } catch (NumberFormatException e) {
            System.out.println("Please enter a number.");
        }
    }

    private void runSelected() {
        if (selected == null) {
            System.out.println("Select a program first.");
            return;
        }
        PrgState state = new PrgState(new MyStack<>(), new MyDictionary<>(),
                new MyList<>(), selected);
        Controller controller = new Controller(new Repository(state), true);
        try {
            controller.allStep();
        } catch (MyException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}