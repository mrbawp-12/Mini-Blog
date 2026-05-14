package post;

import database.PostDB;
import model.Post;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/post")
public class PostDetail extends HttpServlet {
    private final PostDB postDB = new PostDB();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String slug = req.getParameter("slug");

        if (slug == null || slug.equals("")) {
            resp.sendRedirect(req.getContextPath() + "/home");
            return;
        }

        try {
            Post post = postDB.findPublishedBySlug(slug);
            if (post == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Khong tim thay bai viet");
                return;
            }
            req.setAttribute("post", post);
            req.getRequestDispatcher("/WEB-INF/view/post-detail.jsp").forward(req, resp);
        } catch (SQLException exception) {
            throw new ServletException("Khong the tai bai dang.", exception);
        }
    }
}
