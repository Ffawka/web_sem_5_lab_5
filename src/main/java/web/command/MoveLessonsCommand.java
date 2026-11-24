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

import java.util.ArrayList;
import java.util.List;

/**
 * Операция 5: перенести первые занятия указанных дней в конец.
 * GET  → форма ввода дней (comma-separated)
 * POST → вызов LessonDao.moveFirstLessonsToLast(days)
 */
public class MoveLessonsCommand implements Command {

    private static final Logger logger = LoggerFactory.getLogger(MoveLessonsCommand.class);
    private static final LessonDao lessonDao = new LessonDao();

    @Override
    public void execute(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        TemplateEngine engine = ThymeleafConfig.getTemplateEngine(req.getServletContext());
        WebContext ctx = ThymeleafConfig.createWebContext(req, resp);

        if ("POST".equalsIgnoreCase(req.getMethod())) {
            String daysInput = req.getParameter("days");
            if (daysInput != null && !daysInput.isBlank()) {
                List<String> days = new ArrayList<>();
                for (String d : daysInput.split(",")) {
                    String trimmed = d.trim();
                    if (!trimmed.isEmpty()) days.add(trimmed);
                }
                if (!days.isEmpty()) {
                    try {
                        lessonDao.moveFirstLessonsToLast(days);
                        ctx.setVariable("success",
                                "Перенесены первые занятия для дней: " + String.join(", ", days));
                        logger.info("Перенос выполнен для {}", days);
                    } catch (Exception e) {
                        logger.error("Ошибка переноса", e);
                        ctx.setVariable("error", "Ошибка БД: " + e.getMessage());
                    }
                } else {
                    ctx.setVariable("error", "Дни не введены.");
                }
            } else {
                ctx.setVariable("error", "Введите хотя бы один день.");
            }
        }

        resp.setContentType("text/html;charset=UTF-8");
        engine.process("move", ctx, resp.getWriter());
    }
}