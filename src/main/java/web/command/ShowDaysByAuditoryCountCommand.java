package web.command;

import org.thymeleaf.web.servlet.JakartaServletWebApplication;
import org.thymeleaf.context.WebContext;
import dao.LessonDao;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import util.ThymeleafConfig;

import java.util.List;

/**
 * Операция 3: дни недели, в которые используется заданное число разных аудиторий.
 * GET  → форма ввода count
 * POST → вызов LessonDao.getDaysByAuditoryCount(count)
 */
public class ShowDaysByAuditoryCountCommand implements Command {

    private static final Logger logger = LoggerFactory.getLogger(ShowDaysByAuditoryCountCommand.class);
    private static final LessonDao lessonDao = new LessonDao();

    @Override
    public void execute(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        TemplateEngine engine = ThymeleafConfig.getTemplateEngine(req.getServletContext());
        WebContext ctx = ThymeleafConfig.createWebContext(req, resp);

        if ("POST".equalsIgnoreCase(req.getMethod())) {
            String countStr = req.getParameter("count");
            if (countStr != null && !countStr.isBlank()) {
                try {
                    long count = Long.parseLong(countStr.trim());
                    List<String> days = lessonDao.getDaysByAuditoryCount(count);
                    ctx.setVariable("days", days);
                    ctx.setVariable("count", count);
                    logger.info("Найдено дней: {}", days.size());
                } catch (NumberFormatException e) {
                    ctx.setVariable("error", "Количество аудиторий должно быть числом.");
                } catch (Exception e) {
                    logger.error("Ошибка получения дней", e);
                    ctx.setVariable("error", "Ошибка БД: " + e.getMessage());
                }
            } else {
                ctx.setVariable("error", "Введите количество аудиторий.");
            }
        }

        resp.setContentType("text/html;charset=UTF-8");
        engine.process("days", ctx, resp.getWriter());
    }
}