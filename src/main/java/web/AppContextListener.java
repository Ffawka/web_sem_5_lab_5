package web;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Слушатель жизненного цикла приложения.
 * Логирует запуск и остановку сервера Tomcat.
 */
@WebListener
public class AppContextListener implements ServletContextListener {

    private static final Logger logger = LoggerFactory.getLogger(AppContextListener.class);

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        logger.info("Запуск веб-приложения: Система управления расписанием");
        logger.info("Контекст: {}", sce.getServletContext().getContextPath());
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        logger.info("ОСТАНОВКА ВЕБ-ПРИЛОЖЕНИЯ: Система управления расписанием");
        util.JpaConnector.shutdown(); // Корректно закрываем соединения с БД
    }
}