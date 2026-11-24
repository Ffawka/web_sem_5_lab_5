package web.command;

import java.util.HashMap;
import java.util.Map;

/**
 * Задача этого класса — хранить соответствие между URL-адресом (строкой)
 * и объектом-командой, который умеет обрабатывать этот адрес.
 */
public final class CommandFactory {

    // Карта, где ключ — это часть URL (например, "/teachers"),
    // а значение — экземпляр класса-команды (например, ShowActiveTeachersCommand).
    private static final Map<String, Command> COMMANDS = new HashMap<>();

    /**
     * Статический блок инициализации.
     * В Java он выполняется 1 раз при первой загрузке класса в память (при старте Tomcat).
     * Здесь мы регистрируем все наши команды.
     */
    static {
        // Главная страница
        COMMANDS.put("/",            new IndexCommand());
        COMMANDS.put("/index",       new IndexCommand());

        // Регистрация 5 операций из лабораторной работы
        COMMANDS.put("/teachers",    new ShowActiveTeachersCommand());
        COMMANDS.put("/disciplines", new ShowGroupDisciplinesCommand());
        COMMANDS.put("/days",        new ShowDaysByAuditoryCountCommand());
        COMMANDS.put("/assign",      new AssignTeacherCommand());
        COMMANDS.put("/move",        new MoveLessonsCommand());
    }

    /**
     * Приватный конструктор.
     * Запрещает создание экземпляров класса (new CommandFactory()).
     * Мы пользуемся только статическим методом getCommand().
     */
    private CommandFactory() {}

    /**
     * Принимает путь из URL и возвращает нужную команду.
     * @param uri часть URL после /app/ (например, "/assign")
     * @return объект Command или null, если такого адреса нет
     */
    public static Command getCommand(String uri) {
        return COMMANDS.get(uri);
    }
}