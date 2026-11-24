package web.command;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import util.ThymeleafConfig;

/**
 * этот класс выступает в роли Controller.
 * Он не содержит бизнес-логики, его задача — просто подготовить данные
 * и передать управление шаблонизатору (Thymeleaf), который отрисует View (HTML).
 */
public class IndexCommand implements Command {

    @Override
    public void execute(HttpServletRequest req, HttpServletResponse resp) throws Exception {

        // 1. Получаем экземпляр движка Thymeleaf
        TemplateEngine engine = ThymeleafConfig.getTemplateEngine(req.getServletContext());

        // 2. Создаем контекст. Это "корзина", в которую мы можем складывать переменные
        // (например, данные из БД), чтобы потом вывести их в HTML
        WebContext ctx = ThymeleafConfig.createWebContext(req, resp);

        // 3. Устанавливаем заголовки ответа.
        // Предотвращаем краказябры в браузере
        resp.setContentType("text/html;charset=UTF-8");

        // Метод process() берет шаблон с именем "index" (он ищет файл index.html в папке templates),
        // применяет к нему контекст (ctx) и записывает готовый HTML прямо в поток ответа (resp.getWriter()).
        // Пользователь в браузере сразу видит результат.
        engine.process("index", ctx, resp.getWriter());
    }
}