package web.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Set;

/**
 * Первый фильтр цепочки — проверяет, что пользователь аутентифицирован.
 * Пускает без проверки только "публичные" страницы.
 */
public class AuthenticationFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(AuthenticationFilter.class);

    private static final Set<String> PUBLIC_PATHS = Set.of(
            "/login", "/register", "/403"
    );

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest  httpReq  = (HttpServletRequest) req;
        HttpServletResponse httpResp = (HttpServletResponse) resp;

        String path = httpReq.getPathInfo();
        if (path == null || path.isEmpty()) path = "/";

        HttpSession session = httpReq.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;

        if (user == null && !PUBLIC_PATHS.contains(path)) {
            logger.debug("Неавторизованный запрос к {} → редирект на /login", path);
            httpResp.sendRedirect(httpReq.getContextPath() + "/app/login");
            return;
        }

        chain.doFilter(req, resp);
    }
}