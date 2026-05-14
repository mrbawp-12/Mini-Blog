package post;

import database.PostDB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/admin/posts/delete")
public class PostDelete extends HttpServlet {
    private final PostDB postDB = new PostDB();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int id = parseInt(req.getParameter("id"));

        if (id <= 0) {
            resp.sendRedirect(req.getContextPath() + "/admin/posts");
            return;
        }

        try {
            postDB.delete(id);
            req.getSession().setAttribute("flashMessage", "Xoa bai viet thanh cong");
            resp.sendRedirect(req.getContextPath() + "/admin/posts");
        }catch (SQLException exception){
            throw new ServletException("Khong the xoa bai dang.", exception);
        }
    }

    private int parseInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            return 0;
        }
    }
}
