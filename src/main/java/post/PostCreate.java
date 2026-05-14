package post;

import database.CategoryDB;
import database.PostDB;
import model.User;
import model.Post;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.sql.Timestamp;

@WebServlet("/admin/posts/create")
public class PostCreate extends HttpServlet {
    private final PostDB postDB = new PostDB();
    private final CategoryDB categoryDB = new CategoryDB();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        loadForm(req, resp, new Post());
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User currentUser = (User) req.getSession().getAttribute("currentUser");
        Post post = buildPostFromRequest(req);
        post.setAuthorId(currentUser.getId());
        String error = validate(post);
        if (error != null) {
            req.setAttribute("error", error);
            loadForm(req,resp, post);
            return;
        }
        try{
            post.setSlug(PostDB.generateUniqueSlug(post.getTitle(),null));
            post.setPublishedAt("Da dang".equals(post.getStatus()) ? new Timestamp(System.currentTimeMillis()) : null);
            PostDB.insert(post);

            req.getSession().setAttribute("flashMessage", "Tao bai viet thanh cong");
            resp.sendRedirect(req.getContextPath() + "/admin/posts");
        }catch (SQLException exception) {
            throw new ServletException("Khong the tao bai viet moi", exception);
        }
    }

    private void loadForm(HttpServletRequest req, HttpServletResponse resp, Post post) throws ServletException, IOException {
        try{
            req.setAttribute("post", post);
            req.setAttribute("categories", categoryDB.findAll());
            req.getRequestDispatcher("/WEB-INF/admin/post-form.jsp").forward(req, resp);
        }catch (SQLException exception) {
            throw new ServletException("Khong the tai du lieu", exception);
        }
    }

    private Post buildPostFromRequest(HttpServletRequest req) {
        Post post = new Post();
        post.setTitle(trim(req.getParameter("title")));
        post.setSummary(trim(req.getParameter("summary")));
        post.setContent(trim(req.getParameter("content")));
        post.setStatus(trim(req.getParameter("status")));
        post.setCategoryId(parseInt(req.getParameter("categoryId")));
        return post;
    }

    private String validate(Post post) {
        if(post.getTitle().isEmpty()) {
            return "Tieu de khong duoc de trong";
        }
        if(post.getSummary().isEmpty()) {
            return "Tom tat khong duoc de trong";
        }
        if(post.getContent().isEmpty()) {
            return "Noi dung khong duoc de trong";
        }
        if(post.getCategoryId() <= 0) {
            return "Vui long chon danh muc";
        }
        if (!"Da dang".equals(post.getStatus()) && !"Ban nhap".equals(post.getStatus())) {
            return "Trang thai khong hop le";
        }
        return null;
    }

    private int parseInt(String value) {
        try {
            return Integer.parseInt(value);
        }catch (NumberFormatException exception) {
            return 0;
        }
    }
    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
