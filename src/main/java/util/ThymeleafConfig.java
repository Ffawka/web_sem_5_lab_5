package util;

import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

/**
 * Настроен на работу с чистым Jakarta EE (без использования Spring).
 * Реализован по паттерну Singleton (Одиночка), чтобы не создавать
 * новый движок шаблонов на каждый HTTP-запрос.
 */
public final class ThymeleafConfig {

    // volatile гарантирует, что изменения переменной сразу видны всем потокам (безопасность при многопоточности Tomcat)
    private static volatile TemplateEngine engine;

    // Кэшируем объект приложения (появилось в Thymeleaf 3.1)
    private static volatile JakartaServletWebApplication webApplication;

    // Приватный конструктор, чтобы никто не мог сделать new ThymeleafConfig()
    private ThymeleafConfig() {}

    /**
     * Возвращает (или создает при первом вызове) движок Thymeleaf.
     * Используется паттерн Double-Checked Locking для потокобезопасности.
     */
    public static TemplateEngine getTemplateEngine(ServletContext ctx) {
        if (engine == null) {
            synchronized (ThymeleafConfig.class) {
                if (engine == null) {
                    // Ищет шаблоны в classpath (в папке src/main/resources/templates),
                    ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();

                    // Говорим, что шаблоны лежат в папке "templates/" и имеют расширение ".html"
                    resolver.setPrefix("templates/");
                    resolver.setSuffix(".html");

                    resolver.setTemplateMode(TemplateMode.HTML);
                    resolver.setCharacterEncoding("UTF-8");

                    // Кэширование выключено (удобно при разработке: изменения в HTML видны сразу без перезапуска Tomcat)
                    resolver.setCacheable(false);

                    engine = new TemplateEngine();
                    engine.setTemplateResolver(resolver);
                }
            }
        }
        return engine;
    }

    /**
     * Создает контекст для веб-страницы (WebContext)
     * Т.к. Thymeleaf требует сначала "упаковать" запрос в объект IWebExchange.
     */
    public static WebContext createWebContext(HttpServletRequest req, HttpServletResponse resp) {
        if (webApplication == null) {
            synchronized (ThymeleafConfig.class) {
                if (webApplication == null) {
                    // Создаем объект приложения на основе ServletContext
                    webApplication = JakartaServletWebApplication.buildApplication(req.getServletContext());
                }
            }
        }

        // buildExchange(req, resp) - это новый способ передать запрос и ответ в Thymeleaf 3.1.
        return new WebContext(
                webApplication.buildExchange(req, resp),
                req.getLocale(),
                webApplication.getAttributeMap()
        );
    }
}