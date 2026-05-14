package post;

import database.PostDB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/admin/posts")
public class PostList extends HttpServlet {
    private final PostDB postDB = new PostDB();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String keyword = req.getParameter("keyword");
        int page = parsePage(req.getParameter("page"));
        int pageSize = 5;

        try {
            int totalPost = postDB.countAdminPosts(keyword);
            int totalPage = Math.max(1, (int) Math.ceil((double) totalPost / pageSize));
            if (page > totalPage) {
                page = totalPage;
            }

            req.setAttribute("posts", postDB.findAdminPosts(keyword, page, pageSize));
            req.setAttribute("keyword", keyword == null ? "" : keyword.trim());
            req.setAttribute("currentPage", page);
            req.setAttribute("totalPages", totalPage);
            req.getRequestDispatcher("/WEB-INF/admin/post-list.jsp").forward(req, resp);
        }catch (SQLException exception) {
            throw new ServletException("Khong the tai du lieu", exception);
        }
    }

    private int parsePage(String pageValue) {
        try {
            return Math.max(1, Integer.parseInt(pageValue));
        } catch (NumberFormatException exception) {
            return 1;
        }
    }
}
