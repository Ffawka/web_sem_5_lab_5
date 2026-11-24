package web.command;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Базовый интерфейс для всех команд.
 * Благодаря ему, центральный сервлет-диспетчер (FrontControllerServlet)
 * может ничего не знать о конкретных операциях. Он просто вызывает
 * метод execute(), а нужный класс (например, AssignTeacherCommand)
 * подставляется динамически через CommandFactory.
 */
public interface Command {

    /**
     * Выполняет действие, соответствующее данной команде.
     * @param req  HTTP-запрос от клиента (содержит параметры формы, cookies, сессию и т.д.)
     * @param resp HTTP-ответ (используется для отправки HTML обратно в браузер)
     * @throws Exception если во время выполнения возникла ошибка
     *                   (например, ошибка БД, ошибка шаблонизатора Thymeleaf и т.д.)
     */
    void execute(HttpServletRequest req, HttpServletResponse resp) throws Exception;
}