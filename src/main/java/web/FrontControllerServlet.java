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
 * Центральный сервлет-диспетчер.
 *
 * <p>Принимает все запросы по /app/*, определяет команду по URI,
 * а также ведёт учёт сессии и cookie:</p>
 * <ul>
 *   <li>cookie {@code lastVisit} — дата/время предыдущего визита (ISO);</li>
 *   <li>cookie {@code visits}    — счётчик посещений;</li>
 *   <li>в сессию кладёт {@code visitCount} и {@code lastVisitFormatted}
 *       для отображения в шаблонах.</li>
 * </ul>
 */
@WebServlet(name = "FrontControllerServlet", urlPatterns = "/app/*")
public class FrontControllerServlet extends HttpServlet {

    private static final Logger logger = LoggerFactory.getLogger(FrontControllerServlet.class);

    private static final String COOKIE_LAST_VISIT = "lastVisit";
    private static final String COOKIE_VISITS     = "visits";
    private static final int    COOKIE_MAX_AGE   = 60 * 60 * 24 * 365;

    private static final DateTimeFormatter HUMAN_FMT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        process(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        process(req, resp);
    }

    private void process(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // 1. Сессия + учёт визитов
        updateSessionAndCookies(req, resp);

        // 2. Определяем команду по относительному URI
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.isEmpty()) pathInfo = "/";

        logger.debug("FrontController: {} {}", req.getMethod(), pathInfo);

        Command command = CommandFactory.getCommand(pathInfo);
        if (command == null) {
            logger.warn("Неизвестный URI: {}", pathInfo);
            resp.sendError(HttpServletResponse.SC_NOT_FOUND,
                    "Страница не найдена: " + pathInfo);
            return;
        }

        // 3. Передаём управление команде
        try {
            command.execute(req, resp);
        } catch (Exception e) {
            logger.error("Ошибка выполнения команды " + pathInfo, e);
            throw new ServletException(e);
        }
    }

    /**
     * Читает cookie, обновляет счётчик и время, кладёт в сессию.
     * Всё, что нужно отобразить на страницах — уже лежит в сессии.
     */
    private void updateSessionAndCookies(HttpServletRequest req, HttpServletResponse resp) {

        HttpSession session = req.getSession(true);

        String lastVisitIso = null;
        int visits = 0;
        if (req.getCookies() != null) {
            for (Cookie c : req.getCookies()) {
                if (COOKIE_LAST_VISIT.equals(c.getName())) lastVisitIso = c.getValue();
                if (COOKIE_VISITS.equals(c.getName())) {
                    try { visits = Integer.parseInt(c.getValue()); }
                    catch (NumberFormatException ignored) { visits = 0; }
                }
            }
        }

        visits += 1;
        String nowIso = LocalDateTime.now().toString();

        Cookie lastVisitCookie = new Cookie(COOKIE_LAST_VISIT, nowIso);
        lastVisitCookie.setMaxAge(COOKIE_MAX_AGE);
        lastVisitCookie.setPath(req.getContextPath() + "/");
        resp.addCookie(lastVisitCookie);

        Cookie visitsCookie = new Cookie(COOKIE_VISITS, String.valueOf(visits));
        visitsCookie.setMaxAge(COOKIE_MAX_AGE);
        visitsCookie.setPath(req.getContextPath() + "/");
        resp.addCookie(visitsCookie);

        session.setAttribute("visitCount", visits);
        session.setAttribute("lastVisitFormatted", formatPreviousVisit(lastVisitIso));
    }

    private String formatPreviousVisit(String iso) {
        if (iso == null) return "первый визит";
        try {
            return LocalDateTime.parse(iso).format(HUMAN_FMT);
        } catch (Exception e) {
            return iso;
        }
    }
}