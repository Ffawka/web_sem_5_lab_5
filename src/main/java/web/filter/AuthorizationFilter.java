package web.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import model.Role;
import model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Set;

/**
 * Второй фильтр цепочки — проверяет роль пользователя на защищённых ресурсах.
 * В нашем приложении: GUEST не имеет доступа к операциям.
 */
public class AuthorizationFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(AuthorizationFilter.class);

    private static final Set<String> USER_ADMIN_PATHS = Set.of(
            "/teachers", "/disciplines", "/days", "/assign", "/move"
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

        if (user != null && USER_ADMIN_PATHS.contains(path) && user.getRole() == Role.GUEST) {
            logger.info("Отказ в доступе: {} (role=GUEST) → {}", user.getLogin(), path);
            httpResp.sendRedirect(httpReq.getContextPath() + "/app/403");
            return;
        }

        chain.doFilter(req, resp);
    }
}