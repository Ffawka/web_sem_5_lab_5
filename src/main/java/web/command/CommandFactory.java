package web.command;

import java.util.HashMap;
import java.util.Map;

/**
 * Реестр «URI → Command».
 * Пример: GET /app/teachers → ShowActiveTeachersCommand.
 */
public final class CommandFactory {

    private static final Map<String, Command> COMMANDS = new HashMap<>();

    static {
        COMMANDS.put("/",            new IndexCommand());
        COMMANDS.put("/index",       new IndexCommand());

        // 5 операций из лабы 3
        COMMANDS.put("/teachers",    new ShowActiveTeachersCommand());
        COMMANDS.put("/disciplines", new ShowGroupDisciplinesCommand());
        COMMANDS.put("/days",        new ShowDaysByAuditoryCountCommand());
        COMMANDS.put("/assign",      new AssignTeacherCommand());
        COMMANDS.put("/move",        new MoveLessonsCommand());
    }

    private CommandFactory() {}

    public static Command getCommand(String uri) {
        return COMMANDS.get(uri);
    }
}