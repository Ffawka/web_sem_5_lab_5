package web.command;

import org.thymeleaf.web.servlet.JakartaServletWebApplication;
import org.thymeleaf.context.WebContext;
import dao.TeacherDao;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import util.ThymeleafConfig;

/**
 * Операция 4: назначить преподавателя на дисциплину.
 * GET  → форма ввода teacherId, disciplineId
 * POST → вызов TeacherDao.assignTeacherToDiscipline(teacherId, disciplineId)
 */
public class AssignTeacherCommand implements Command {

    private static final Logger logger = LoggerFactory.getLogger(AssignTeacherCommand.class);
    private static final TeacherDao teacherDao = new TeacherDao();

    @Override
    public void execute(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        TemplateEngine engine = ThymeleafConfig.getTemplateEngine(req.getServletContext());
        WebContext ctx = ThymeleafConfig.createWebContext(req, resp);

        if ("POST".equalsIgnoreCase(req.getMethod())) {
            String tIdStr = req.getParameter("teacherId");
            String dIdStr = req.getParameter("disciplineId");
            if (tIdStr != null && !tIdStr.isBlank() && dIdStr != null && !dIdStr.isBlank()) {
                try {
                    int teacherId = Integer.parseInt(tIdStr.trim());
                    int disciplineId = Integer.parseInt(dIdStr.trim());
                    teacherDao.assignTeacherToDiscipline(teacherId, disciplineId);
                    ctx.setVariable("success",
                            "Операция выполнена: преподаватель ID=" + teacherId
                                    + " → дисциплина ID=" + disciplineId);
                    logger.info("Назначение выполнено");
                } catch (NumberFormatException e) {
                    ctx.setVariable("error", "ID должны быть числами.");
                } catch (Exception e) {
                    logger.error("Ошибка назначения", e);
                    ctx.setVariable("error", "Ошибка БД: " + e.getMessage());
                }
            } else {
                ctx.setVariable("error", "Заполните оба поля.");
            }
        }

        resp.setContentType("text/html;charset=UTF-8");
        engine.process("assign", ctx, resp.getWriter());
    }
}