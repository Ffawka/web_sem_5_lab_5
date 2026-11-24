package web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import web.command.Command;
import web.command.CommandFactory;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Перехватывает все запросы, начинающиеся с /app/*, и перенаправляет их
 * в соответствующие классы-команды.
 */
// Аннотация @WebServlet заменяет собой настройку в web.xml.
// urlPatterns = "/app/*" означает, что сервлет будет ловить всё, что идет после /lab5/app/
@WebServlet(name = "FrontControllerServlet", urlPatterns = "/app/*")
public class FrontControllerServlet extends HttpServlet {

    private static final Logger logger = LoggerFactory.getLogger(FrontControllerServlet.class);

    // Константы для работы с cookie
    private static final String COOKIE_LAST_VISIT = "lastVisit";
    private static final String COOKIE_VISITS     = "visits";
    private static final int    COOKIE_MAX_AGE   = 60 * 60 * 24 * 365; // 1 год (в секундах)

    private static final DateTimeFormatter HUMAN_FMT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    // Согласно стандарту HTTP, GET-запросы (переход по ссылкам) и POST-запросы (отправка форм)
    // обрабатываются разными методами. Мы просто перенаправляем оба в единый метод process().
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        process(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        process(req, resp);
    }

    private void process(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        // 1: Работа с сессией и Cookie
        updateSessionAndCookies(req, resp);

        // 2: Определяем, какую команду вызвать
        // getPathInfo() возвращает часть URL после /app/.
        // Например, для http://localhost:8080/lab5/app/assign он вернет "/assign".
        String pathInfo = req.getPathInfo();

        // Если пользователь зашел просто на /app/ (без пути), считаем, что это главная страница "/"
        if (pathInfo == null || pathInfo.isEmpty()) pathInfo = "/";

        logger.debug("FrontController получил запрос: {} {}", req.getMethod(), pathInfo);

        // Обращаемся к нашей фабрике, чтобы получить нужный объект-команду
        Command command = CommandFactory.getCommand(pathInfo);

        // Если такой команды нет (пользователь ввел левый URL) — выдаем ошибку 404
        if (command == null) {
            logger.warn("Неизвестный URI: {}", pathInfo);
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Страница не найдена: " + pathInfo);
            return;
        }

        // 3. Передаём управление команде
        try {
            command.execute(req, resp);
        } catch (Exception e) {
            // Логируем ошибку с полным стектрейсом (для разработчика)
            logger.error("КРИТИЧЕСКАЯ ОШИБКА при выполнении команды " + pathInfo, e);

            // Показываем пользователю красивую страницу ошибки
            try {
                org.thymeleaf.TemplateEngine engine = util.ThymeleafConfig.getTemplateEngine(req.getServletContext());
                org.thymeleaf.context.WebContext ctx = util.ThymeleafConfig.createWebContext(req, resp);

                // Передаем понятный текст ошибки в HTML
                ctx.setVariable("errorMessage", "Детали сбоя: " + e.getMessage());

                resp.setContentType("text/html;charset=UTF-8");
                resp.setStatus(500); // Статус 500 - Внутренняя ошибка сервера
                engine.process("error", ctx, resp.getWriter());
            } catch (Exception ex) {
                throw new ServletException(e);
            }
        }
    }

    private void updateSessionAndCookies(HttpServletRequest req, HttpServletResponse resp) {

        // Получаем текущую сессию. Аргумент true означает: "если сессии нет, создай новую".
        HttpSession session = req.getSession(true);

        String lastVisitIso = null;
        int visits = 0;

        // Читаем куки, которые браузер прислал вместе с запросом
        if (req.getCookies() != null) {
            for (Cookie c : req.getCookies()) {
                // Ищем наши куки со временем прошлого визита
                if (COOKIE_LAST_VISIT.equals(c.getName())) lastVisitIso = c.getValue();
                // Ищем наши куки со счетчиком визитов
                if (COOKIE_VISITS.equals(c.getName())) {
                    try { visits = Integer.parseInt(c.getValue()); }
                    catch (NumberFormatException ignored) { visits = 0; } // защита от порчи куки
                }
            }
        }

        // Увеличиваем счетчик посещений
        visits += 1;
        // Запоминаем текущее время в формате 2026-11-24T13:57:26.472
        String nowIso = LocalDateTime.now().toString();

        // Создаем новые куки для времени последнего визита (она перезапишет старую в браузере)
        Cookie lastVisitCookie = new Cookie(COOKIE_LAST_VISIT, nowIso);
        lastVisitCookie.setMaxAge(COOKIE_MAX_AGE); // Хранить 1 год
        lastVisitCookie.setPath(req.getContextPath() + "/"); // Куки доступны для всего приложения /lab5/
        resp.addCookie(lastVisitCookie);

        // Создаем новые куки для счетчика посещений
        Cookie visitsCookie = new Cookie(COOKIE_VISITS, String.valueOf(visits));
        visitsCookie.setMaxAge(COOKIE_MAX_AGE);
        visitsCookie.setPath(req.getContextPath() + "/");
        resp.addCookie(visitsCookie);

        // чтобы вывести это на HTML-странице, кладем данные в сессию.
        // Thymeleaf прочитает их
        session.setAttribute("visitCount", visits);
        session.setAttribute("lastVisitFormatted", formatPreviousVisit(lastVisitIso));
    }

    /**
     * Красиво форматирует ISO-дату для отображения пользователю.
     */
    private String formatPreviousVisit(String iso) {
        if (iso == null) return "первый визит";
        try {
            return LocalDateTime.parse(iso).format(HUMAN_FMT);
        } catch (Exception e) {
            return iso; // если дата битая, возвращаем как есть
        }
    }
}