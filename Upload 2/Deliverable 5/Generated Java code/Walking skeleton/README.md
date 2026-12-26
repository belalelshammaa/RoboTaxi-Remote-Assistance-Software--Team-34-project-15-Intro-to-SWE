# RAS walking skeleton (UC13)

The 106 classes were generated with the Java extension of StarUML from `Final class diagram.mdj`.
These parts are not generated: `Main.java`, the method bodies of UC13 with their sample rows, a few getters and setters, one constructor in `SupervisorAlertHandler`, and the word `abstract` on `AuthorizedOperator.canAssist()`.

Compile and run with JDK 11 or later (macOS, Linux or Git Bash):

    javac -d out $(find src -name "*.java")
    java -cp out ras.Main
