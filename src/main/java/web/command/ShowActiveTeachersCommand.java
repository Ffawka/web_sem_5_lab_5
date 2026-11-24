package web.command;

import org.thymeleaf.web.servlet.JakartaServletWebApplication;
import org.thymeleaf.context.WebContext;
import dao.TeacherDao;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Teacher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import util.ThymeleafConfig;

import java.util.List;

/**
 * Операция 1: преподаватели, ведущие занятия в указанный день в указанной аудитории.
 * GET  → форма ввода
 * POST → вызов TeacherDao.getActiveTeachers(day, auditory)
 */
public class ShowActiveTeachersCommand implements Command {

    private static final Logger logger = LoggerFactory.getLogger(ShowActiveTeachersCommand.class);
    private static final TeacherDao teacherDao = new TeacherDao();

    @Override
    public void execute(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        TemplateEngine engine = ThymeleafConfig.getTemplateEngine(req.getServletContext());
        WebContext ctx = ThymeleafConfig.createWebContext(req, resp);

        if ("POST".equalsIgnoreCase(req.getMethod())) {
            String day = req.getParameter("day");
            String auditory = req.getParameter("auditory");

            if (day != null && !day.isBlank() && auditory != null && !auditory.isBlank()) {
                try {
                    List<Teacher> teachers = teacherDao.getActiveTeachers(day.trim(), auditory.trim());
                    ctx.setVariable("teachers", teachers);
                    ctx.setVariable("day", day.trim());
                    ctx.setVariable("auditory", auditory.trim());
                    logger.info("Найдено преподавателей: {}", teachers.size());
                } catch (Exception e) {
                    logger.error("Ошибка получения преподавателей", e);
                    ctx.setVariable("error", "Ошибка БД: " + e.getMessage());
                }
            } else {
                ctx.setVariable("error", "Заполните все поля.");
            }
        }

        resp.setContentType("text/html;charset=UTF-8");
        engine.process("teachers", ctx, resp.getWriter());
    }
}