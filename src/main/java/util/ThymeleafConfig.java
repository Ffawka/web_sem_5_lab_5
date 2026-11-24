package util;

import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

public final class ThymeleafConfig {

    private static volatile TemplateEngine engine;
    // Кэшируем объект приложения
    private static volatile JakartaServletWebApplication webApplication;

    private ThymeleafConfig() {}

    public static TemplateEngine getTemplateEngine(ServletContext ctx) {
        if (engine == null) {
            synchronized (ThymeleafConfig.class) {
                if (engine == null) {
                    ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
                    resolver.setPrefix("templates/");
                    resolver.setSuffix(".html");
                    resolver.setTemplateMode(TemplateMode.HTML);
                    resolver.setCharacterEncoding("UTF-8");
                    resolver.setCacheable(false);

                    engine = new TemplateEngine();
                    engine.setTemplateResolver(resolver);
                }
            }
        }
        return engine;
    }

    // НОВЫЙ МЕТОД: создаёт WebContext без ошибок
    public static WebContext createWebContext(HttpServletRequest req, HttpServletResponse resp) {
        if (webApplication == null) {
            synchronized (ThymeleafConfig.class) {
                if (webApplication == null) {
                    webApplication = JakartaServletWebApplication.buildApplication(req.getServletContext());
                }
            }
        }
        return new WebContext(
                webApplication.buildExchange(req, resp),
                req.getLocale(),
                webApplication.getAttributeMap()
        );
    }
}