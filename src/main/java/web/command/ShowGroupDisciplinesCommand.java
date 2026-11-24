package web.command;

import org.thymeleaf.web.servlet.JakartaServletWebApplication;
import org.thymeleaf.context.WebContext;
import dao.DisciplineDao;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Discipline;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import util.ThymeleafConfig;

import java.util.List;

/**
 * Операция 2: список дисциплин заданной группы.
 * GET  → форма ввода groupId
 * POST → вызов DisciplineDao.getDisciplinesByGroup(groupId)
 */
public class ShowGroupDisciplinesCommand implements Command {

    private static final Logger logger = LoggerFactory.getLogger(ShowGroupDisciplinesCommand.class);
    private static final DisciplineDao disciplineDao = new DisciplineDao();

    @Override
    public void execute(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        TemplateEngine engine = ThymeleafConfig.getTemplateEngine(req.getServletContext());
        WebContext ctx = ThymeleafConfig.createWebContext(req, resp);

        if ("POST".equalsIgnoreCase(req.getMethod())) {
            String groupIdStr = req.getParameter("groupId");
            if (groupIdStr != null && !groupIdStr.isBlank()) {
                try {
                    int groupId = Integer.parseInt(groupIdStr.trim());
                    List<Discipline> disciplines = disciplineDao.getDisciplinesByGroup(groupId);
                    ctx.setVariable("disciplines", disciplines);
                    ctx.setVariable("groupId", groupId);
                    logger.info("Найдено дисциплин: {}", disciplines.size());
                } catch (NumberFormatException e) {
                    ctx.setVariable("error", "ID группы должен быть числом.");
                } catch (Exception e) {
                    logger.error("Ошибка получения дисциплин", e);
                    ctx.setVariable("error", "Ошибка БД: " + e.getMessage());
                }
            } else {
                ctx.setVariable("error", "Введите ID группы.");
            }
        }

        resp.setContentType("text/html;charset=UTF-8");
        engine.process("disciplines", ctx, resp.getWriter());
    }
}