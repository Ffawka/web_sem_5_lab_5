package web.command;

import dao.UserDao;
import jakarta.servlet.http.*;
import model.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import util.ThymeleafConfig;

public class RegisterCommand implements Command {

    private static final Logger logger = LoggerFactory.getLogger(RegisterCommand.class);
    private static final UserDao userDao = new UserDao();

    @Override
    public void execute(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        TemplateEngine engine = ThymeleafConfig.getTemplateEngine(req.getServletContext());
        WebContext ctx = ThymeleafConfig.createWebContext(req, resp);

        if ("POST".equalsIgnoreCase(req.getMethod())) {
            String login   = req.getParameter("login");
            String password= req.getParameter("password");
            String confirm = req.getParameter("confirmPassword");
            String roleStr = req.getParameter("role");

            if (login == null || login.isBlank()
                    || password == null || password.isEmpty()) {
                ctx.setVariable("error", "Заполните все поля.");
            } else if (!password.equals(confirm)) {
                ctx.setVariable("error", "Пароли не совпадают.");
            } else {
                try {
                    if (userDao.findByLogin(login.trim()) != null) {
                        ctx.setVariable("error", "Пользователь с таким логином уже существует.");
                    } else {
                        Role role = Role.USER; // по умолчанию
                        if (roleStr != null && !roleStr.isBlank()) {
                            try { role = Role.valueOf(roleStr.toUpperCase()); }
                            catch (IllegalArgumentException ignored) { /* оставляем USER */ }
                        }
                        userDao.createUser(login.trim(), password, role);
                        logger.info("Зарегистрирован пользователь: {} (role={})", login, role);
                        ctx.setVariable("success",
                                "Регистрация успешна. Теперь можно войти.");
                    }
                } catch (Exception e) {
                    logger.error("Ошибка регистрации", e);
                    ctx.setVariable("error", "Ошибка БД: " + e.getMessage());
                }
            }
        }

        resp.setContentType("text/html;charset=UTF-8");
        engine.process("register", ctx, resp.getWriter());
    }
}