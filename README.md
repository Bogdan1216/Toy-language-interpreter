# Toy-language-interpreter

Toy-language interpreter for Advanced Programming Methods. Includes typed
variables, arithmetic, logic and relational expressions, conditionals, file I/O,
heap references, safe garbage collection and while loops.

## Requirements

- JDK 25, as configured by the Gradle Java toolchain. Set `JAVA_HOME` to its
  installation directory if needed.
- Use the included Gradle wrapper; no separate Gradle installation is required.
  The first build needs internet access to download Gradle and dependencies.

## Build and run

Run these commands from the repository root in Windows PowerShell:

```powershell
.\gradlew.bat build
.\gradlew.bat test
.\gradlew.bat run
```

On Linux/macOS, use `./gradlew` instead of `.\gradlew.bat`.
`build` compiles the project, runs the tests and creates the application
distributions. The HTML test report is in `app/build/reports/tests/test/index.html`.

## Examples

Enter an example number in the command menu, or `0` to exit.
Each example can run once per application session; restart the application to
run it again.

| Option | Demonstrates | Expected output values |
| --- | --- | --- |
| 1 | Integer declaration and assignment | `2` |
| 2 | Arithmetic expressions | `18` |
| 3 | Boolean condition and branching | `2` |
| 4 | Open, read and close a file | `15`, `50` with the supplied `test.in` |
| 5 | Relational comparison | `5` |
| 6 | Heap allocation and nested references | `(1, int)`, `(2, Ref(int))` |
| 7 | Reading through heap references | `20`, `25` |
| 8 | Updating a heap location | `20`, `35` |
| 9 | Preserving indirectly reachable heap locations during GC | `20` |
| 10 | While loop | `4`, `3`, `2`, `1`, `0` |

The console also displays execution states. Example 4 reads `test.in` from the
repository root; the Gradle run task uses that directory as its working directory.

## Execution logs

Each example appends states to `log1.txt` through `log10.txt` in the repository
root. Each snapshot contains `ExeStack`, `SymTable`, `Out`, `FileTable` and `Heap`.
The initial state is logged once, followed by a snapshot before and after garbage
collection for every execution step. Heap addresses are sorted in the log.

The safe collector keeps locations reachable directly from the symbol table or
indirectly through other heap references. Example 9 demonstrates why keeping only
direct references would be incorrect.
