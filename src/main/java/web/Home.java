package web;

import database.PostDB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet(urlPatterns = {"", "/home"})
public class Home extends HttpServlet {
    private final PostDB postDB = new PostDB();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String keyword = request.getParameter("keyword");
        int page = parsePage(request.getParameter("page"));
        int pageSize = 5;

        try {
            int totalPosts = postDB.countPublished(keyword);
            int totalPages = Math.max(1, (int) Math.ceil((double) totalPosts / pageSize));
            if (page > totalPages) {
                page = totalPages;
            }

            request.setAttribute("posts", postDB.findPublished(keyword, page, pageSize));
            request.setAttribute("keyword", keyword == null ? "" : keyword.trim());
            request.setAttribute("currentPage", page);
            request.setAttribute("totalPages", totalPages);
            request.getRequestDispatcher("/WEB-INF/view/home.jsp").forward(request, response);
        } catch (SQLException exception) {
            throw new ServletException("Cannot load posts.", exception);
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
