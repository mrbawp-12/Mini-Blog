package filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.UUID;

public class Csrf extends HttpFilter implements Filter {
    @Override
    public void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpSession session = request.getSession();
        String csrfToken = (String) session.getAttribute("_csrf");

        if (csrfToken == null) {
            csrfToken = UUID.randomUUID().toString();
            session.setAttribute("_csrf", csrfToken);
        }
        request.setAttribute("csrfToken", csrfToken);

        if ("Post".equalsIgnoreCase(request.getMethod())) {
            String requestToken = request.getParameter("_csrf");
            if (requestToken == null || !requestToken.equals(csrfToken)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "CSRF token sai");
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
