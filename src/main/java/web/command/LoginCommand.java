package web.command;

import dao.UserDao;
import jakarta.servlet.http.*;
import model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import util.PasswordUtil;
import util.ThymeleafConfig;

public class LoginCommand implements Command {

    private static final Logger logger = LoggerFactory.getLogger(LoginCommand.class);
    private static final UserDao userDao = new UserDao();

    @Override
    public void execute(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        TemplateEngine engine = ThymeleafConfig.getTemplateEngine(req.getServletContext());
        WebContext ctx = ThymeleafConfig.createWebContext(req, resp);

        if ("POST".equalsIgnoreCase(req.getMethod())) {
            String login = req.getParameter("login");
            String password = req.getParameter("password");

            if (login == null || login.isBlank()
                    || password == null || password.isEmpty()) {
                ctx.setVariable("error", "Введите логин и пароль.");
            } else {
                try {
                    User user = userDao.findByLogin(login.trim());
                    if (user == null
                            || !PasswordUtil.verify(password, user.getSalt(), user.getPasswordHash())) {
                        ctx.setVariable("error", "Неверный логин или пароль.");
                        logger.info("Неудачная попытка входа: {}", login);
                    } else {
                        HttpSession session = req.getSession(true);
                        session.setAttribute("user", user);
                        logger.info("Успешный вход: {} (role={})", user.getLogin(), user.getRole());
                        resp.sendRedirect(req.getContextPath() + "/app/home");
                        return;
                    }
                } catch (Exception e) {
                    logger.error("Ошибка при входе", e);
                    ctx.setVariable("error", "Ошибка БД: " + e.getMessage());
                }
            }
        }

        resp.setContentType("text/html;charset=UTF-8");
        engine.process("login", ctx, resp.getWriter());
    }
}