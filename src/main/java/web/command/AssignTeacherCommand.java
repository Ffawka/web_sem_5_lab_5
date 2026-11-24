package web.command;

import dao.TeacherDao;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import util.ThymeleafConfig;

/**
 * назначить преподавателя на дисциплину.
 * 1. GET-запрос  → просто показываем HTML-форму (ничего не сохраняем).
 * 2. POST-запрос → берем данные из формы, обращаемся к БД через DAO,
 *                  показываем результат (успех или ошибку) на той же странице.
 */
public class AssignTeacherCommand implements Command {

    private static final Logger logger = LoggerFactory.getLogger(AssignTeacherCommand.class);

    // Создаем DAO один раз (он не хранит состояние, поэтому безопасен для переиспользования)
    private static final TeacherDao teacherDao = new TeacherDao();

    @Override
    public void execute(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        // 1. Инициализируем движок Thymeleaf и контекст (куда мы будем класть данные для HTML)
        TemplateEngine engine = ThymeleafConfig.getTemplateEngine(req.getServletContext());
        WebContext ctx = ThymeleafConfig.createWebContext(req, resp);

        // 2. Проверяем метод запроса. Если это отправка формы (POST) — обрабатываем данные.
        // Если GET — просто пропускаем этот блок и показываем пустую форму.
        if ("POST".equalsIgnoreCase(req.getMethod())) {

            // Получаем данные, которые пользователь ввел в поля <input name="...">
            String tIdStr = req.getParameter("teacherId");
            String dIdStr = req.getParameter("disciplineId");

            if (tIdStr != null && !tIdStr.isBlank() && dIdStr != null && !dIdStr.isBlank()) {
                try {
                    // Парсим строки в числа
                    int teacherId = Integer.parseInt(tIdStr.trim());
                    int disciplineId = Integer.parseInt(dIdStr.trim());

                    // ВЫЗОВ DAO: назначаем преподавателя
                    teacherDao.assignTeacherToDiscipline(teacherId, disciplineId);

                    // Если ошибок нет, кладем сообщение об успехе в контекст для HTML
                    ctx.setVariable("success",
                            "Операция выполнена: преподаватель ID=" + teacherId
                                    + " → дисциплина ID=" + disciplineId);
                    logger.info("Назначение выполнено: teacherId={}, disciplineId={}", teacherId, disciplineId);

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

        // 3. Устанавливаем кодировку и отдаем HTML-страницу "assign.html" пользователю.
        // Thymeleaf возьмет переменные "success" или "error" из контекста и вставит их в HTML.
        resp.setContentType("text/html;charset=UTF-8");
        engine.process("assign", ctx, resp.getWriter());
    }
}