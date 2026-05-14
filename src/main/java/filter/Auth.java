package filter;

import model.User;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;

public class Auth extends HttpFilter implements Filter {
    @Override
    public void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws IOException, ServletException {
        // kiem tra session dang ton tai
        HttpSession session = request.getSession(false);
        // currentUser la thong tin dang nhap da duoc LoginWeb luu vao session.
        User currentUser = session == null ? null : (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            // neu chua dang nhap thi chuyen ve trang login
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        if (!currentUser.isAdmin()) {
            // khong phai admin thi khong dc truy cap vao trang quan tri
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Ban khong co quyen truy cap vao trang nay");
            return;
        }
        // la admin thi cho phep truy cap vao trang quan tri
        chain.doFilter(request, response);
    }
}
