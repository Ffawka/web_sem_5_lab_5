package web.command;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import util.ThymeleafConfig;

public class HomeCommand implements Command {

    @Override
    public void execute(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        TemplateEngine engine = ThymeleafConfig.getTemplateEngine(req.getServletContext());
        WebContext ctx = ThymeleafConfig.createWebContext(req, resp);
        resp.setContentType("text/html;charset=UTF-8");
        engine.process("home", ctx, resp.getWriter());
    }
}