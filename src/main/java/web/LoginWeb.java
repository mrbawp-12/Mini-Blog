package web;

import database.UserDB;
import model.User;
import util.PasswordUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/login")
public class LoginWeb extends HttpServlet {
    // userDB lay thong tin user tu database
    private final UserDB userDB = new UserDB();

    @Override
    // Xu ly khi nguoi dung mo trang /login bang phuong thuc GET.
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // getSession(false) chi lay session dang co, khong tao session moi khi chua dang nhap.
        HttpSession session = request.getSession(false);
        // Neu session ton tai thi lay user dang dang nhap tu session.
        User currentUser = session == null ? null : (User) session.getAttribute("currentUser");
        if (currentUser != null) {
            // Da dang nhap thi khong hien lai form, ma dua user ve dung trang theo role.
            redirectAfterLogin(request, response, currentUser);
            return;
        }
        // neu chua dang nhap thi se chuyen den trang login
        request.getRequestDispatcher("/WEB-INF/auth/login.jsp").forward(request, response);
    }

    @Override
    // Xu ly khi nguoi dung submit form /login bang phuong thuc POST.
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Lay va cat khoang trang thua cua username/password tu form.
        String username = trim(request.getParameter("username"));
        String password = trim(request.getParameter("password"));

        if (username == null || password == null) {
            // bao loi va hien lai form neu thieu du lieu
            request.setAttribute("error", "Vui long dien day du ten dang nhap va mat khau");
            request.getRequestDispatcher("/WEB-INF/auth/login.jsp").forward(request, response);
            return;
        }

        try {
            // tim user theo username trong database
            User user = userDB.findByUsername(username);
            if (user == null || !PasswordUtil.matches(password, user.getPasswordHash())) {
                // bao loi dang nhap khi dien sai
                request.setAttribute("error", "Ten dang nhap hoac mat khau khong dung");
                request.getRequestDispatcher("/WEB-INF/auth/login.jsp").forward(request, response);
                return;
            }

            // tao,lay session va luu user hien tai vao session.
            HttpSession session = request.getSession();
            session.setAttribute("currentUser", user);
            session.setAttribute("flashMessage", "Dang nhap thanh cong");
            redirectAfterLogin(request, response, user);
        } catch (SQLException exception) {
            throw new ServletException("Khong the dang nhap.", exception);
        }
    }

    // admin vao trang quan tri
    private void redirectAfterLogin(HttpServletRequest request, HttpServletResponse response, User user) throws IOException {
        String target = user.isAdmin() ? "/admin/posts" : "/home";
        response.sendRedirect(request.getContextPath() + target);
    }

    // Ham tien ich giup tranh loi NullPointerException khi cat khoang trang.
    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
