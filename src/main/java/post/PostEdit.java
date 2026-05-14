package post;

import database.CategoryDB;
import database.PostDB;
import model.Post;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.Timestamp;

@WebServlet("/admin/posts/edit")
public class PostEdit extends HttpServlet {
    private final PostDB postDB = new PostDB();
    private final CategoryDB categoryDB = new CategoryDB();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int id = parseInt(req.getParameter("id"));

        try {
            Post post = postDB.findById(id);
            if (post == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Khong tim thay bai dang");
                return;
            }

            loadForm(req, resp, post);
        } catch (SQLException exception) {
            throw new ServletException("Khong the tai du lieu", exception);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int id = parseInt(req.getParameter("id"));

        try {
            Post existingPost = postDB.findById(id);
            if (existingPost == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Khong tim thay bai dang");
                return;
            }

            Post post = buildPostFromRequest(req);
            post.setId(id);
            post.setAuthorId(existingPost.getAuthorId());
            String error = validate(post);
            if (error != null) {
                req.setAttribute("error", error);
                loadForm(req, resp, post);
                return;
            }

            post.setSlug(PostDB.generateUniqueSlug(post.getTitle(), id));
            if ("Da dang".equals(post.getStatus())) {
                post.setPublishedAt(existingPost.getPublishedAt() == null ? new Timestamp(System.currentTimeMillis()) : existingPost.getPublishedAt());
            } else {
                post.setPublishedAt(null);
            }

            PostDB.update(post);
            req.getSession().setAttribute("flashMessage", "Cap nhat bai viet thanh cong");
            resp.sendRedirect(req.getContextPath() + "/admin/posts");
        } catch (SQLException exception) {
            throw new ServletException("Khong the cap nhat bai viet", exception);
        }
    }

    private void loadForm(HttpServletRequest req, HttpServletResponse resp, Post post) throws ServletException, IOException {
        try {
            req.setAttribute("post", post);
            req.setAttribute("categories", categoryDB.findAll());
            req.getRequestDispatcher("/WEB-INF/admin/post-form.jsp").forward(req, resp);
        } catch (SQLException exception) {
            throw new ServletException("Khong the tai du lieu", exception);
        }
    }

    private Post buildPostFromRequest(HttpServletRequest req) {
        Post post = new Post();
        post.setTitle(trim(req.getParameter("title")));
        post.setContent(trim(req.getParameter("content")));
        post.setSummary(trim(req.getParameter("summary")));
        post.setStatus(trim(req.getParameter("status")));
        post.setCategoryId(parseInt(req.getParameter("categoryId")));
        return post;
    }

    private String validate(Post post) {
        if (post.getTitle().isEmpty()) {
            return "Tieu de khong duoc de trong";
        }
        if (post.getSummary().isEmpty()) {
            return "Tom tat khong duoc de trong";
        }
        if (post.getContent().isEmpty()) {
            return "Noi dung khong duoc de trong";
        }
        if (post.getCategoryId() <= 0) {
            return "Vui long chon danh muc";
        }
        if (!"Da dang".equals(post.getStatus()) && !"Ban nhap".equals(post.getStatus())) {
            return "Trang thai khong hop le";
        }
        return null;
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private int parseInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            return 0;
        }
    }
}
