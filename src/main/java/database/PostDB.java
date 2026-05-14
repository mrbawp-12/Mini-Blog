package database;

import model.Post;
import database.DBConnection;
import util.SlugUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class PostDB {
    public List<Post> findPublished(String keyword, int page, int pageSize) throws SQLException {
        List<Post> posts = new ArrayList<>();
        String sql = "SELECT p.id, p.title, p.slug, p.summary, p.content, p.status, p.category_id, c.name AS category_name, "
                + "p.author_id, u.username AS author_username, p.created_at, p.updated_at, p.published_at "
                + "FROM posts p "
                + "JOIN categories c ON p.category_id = c.id "
                + "JOIN users u ON p.author_id = u.id "
                + "WHERE p.status = 'Da dang' AND (LOWER(p.title) LIKE ? OR LOWER(p.summary) LIKE ?) "
                + "ORDER BY p.published_at DESC, p.id DESC LIMIT ? OFFSET ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            String searchValue = toLikeKeyword(keyword);
            preparedStatement.setString(1, searchValue);
            preparedStatement.setString(2, searchValue);
            preparedStatement.setInt(3, pageSize);
            preparedStatement.setInt(4, (page - 1) * pageSize);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    posts.add(mapRow(resultSet));
                }
            }
        }

        return posts;
    }

    public int countPublished(String keyword) throws SQLException {
        String sql = "SELECT COUNT(*) FROM posts WHERE status = 'Da dang' AND (LOWER(title) LIKE ? OR LOWER(summary) LIKE ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            String searchValue = toLikeKeyword(keyword);
            preparedStatement.setString(1, searchValue);
            preparedStatement.setString(2, searchValue);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }

        return 0;
    }

    public Post findPublishedBySlug(String slug) throws SQLException {
        String sql = "SELECT p.id, p.title, p.slug, p.summary, p.content, p.status, p.category_id, c.name AS category_name, "
                + "p.author_id, u.username AS author_username, p.created_at, p.updated_at, p.published_at "
                + "FROM posts p "
                + "JOIN categories c ON p.category_id = c.id "
                + "JOIN users u ON p.author_id = u.id "
                + "WHERE p.slug = ? AND p.status = 'Da dang'";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, slug);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return mapRow(resultSet);
                }
            }
        }

        return null;
    }

    public List<Post> findAdminPosts(String keyword, int page, int pageSize) throws SQLException {
        List<Post> posts = new ArrayList<>();
        String sql = "SELECT p.id, p.title, p.slug, p.summary, p.content, p.status, p.category_id, c.name AS category_name, "
                + "p.author_id, u.username AS author_username, p.created_at, p.updated_at, p.published_at "
                + "FROM posts p "
                + "JOIN categories c ON p.category_id = c.id "
                + "JOIN users u ON p.author_id = u.id "
                + "WHERE LOWER(p.title) LIKE ? OR LOWER(p.summary) LIKE ? "
                + "ORDER BY p.created_at DESC, p.id DESC LIMIT ? OFFSET ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            String searchValue = toLikeKeyword(keyword);
            preparedStatement.setString(1, searchValue);
            preparedStatement.setString(2, searchValue);
            preparedStatement.setInt(3, pageSize);
            preparedStatement.setInt(4, (page - 1) * pageSize);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    posts.add(mapRow(resultSet));
                }
            }
        }

        return posts;
    }

    public int countAdminPosts(String keyword) throws SQLException {
        String sql = "SELECT COUNT(*) FROM posts WHERE LOWER(title) LIKE ? OR LOWER(summary) LIKE ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            String searchValue = toLikeKeyword(keyword);
            preparedStatement.setString(1, searchValue);
            preparedStatement.setString(2, searchValue);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }

        return 0;
    }

    // tim theo id
    public Post findById(int id) throws SQLException {
        String sql = "SELECT p.id, p.title, p.slug, p.summary, p.content, p.status, p.category_id, c.name AS category_name, "
                + "p.author_id, u.username AS author_username, p.created_at, p.updated_at, p.published_at "
                + "FROM posts p "
                + "JOIN categories c ON p.category_id = c.id "
                + "JOIN users u ON p.author_id = u.id "
                + "WHERE p.id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, id);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return mapRow(resultSet);
                }
            }
        }

        return null;
    }

    public static int insert(Post post) throws SQLException {
        String sql = "INSERT INTO posts (title, slug, summary, content, status, category_id, author_id, published_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preparedStatement.setString(1, post.getTitle());
            preparedStatement.setString(2, post.getSlug());
            preparedStatement.setString(3, post.getSummary());
            preparedStatement.setString(4, post.getContent());
            preparedStatement.setString(5, post.getStatus());
            preparedStatement.setInt(6, post.getCategoryId());
            preparedStatement.setInt(7, post.getAuthorId());
            preparedStatement.setTimestamp(8, post.getPublishedAt());
            preparedStatement.executeUpdate();

            try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        }

        return 0;
    }

    public static void update(Post post) throws SQLException {
        String sql = "UPDATE posts SET title = ?, slug = ?, summary = ?, content = ?, status = ?, category_id = ?, published_at = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, post.getTitle());
            preparedStatement.setString(2, post.getSlug());
            preparedStatement.setString(3, post.getSummary());
            preparedStatement.setString(4, post.getContent());
            preparedStatement.setString(5, post.getStatus());
            preparedStatement.setInt(6, post.getCategoryId());
            preparedStatement.setTimestamp(7, post.getPublishedAt());
            preparedStatement.setInt(8, post.getId());
            preparedStatement.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM posts WHERE id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, id);
            preparedStatement.executeUpdate();
        }
    }

    public static String generateUniqueSlug(String title, Integer excludePostId) throws SQLException {
        String baseSlug = SlugUtil.toSlug(title);
        String candidate = baseSlug;
        int index = 1;

        while (slugExists(candidate, excludePostId)) {
            candidate = baseSlug + "-" + index;
            index++;
        }

        return candidate;
    }

    private static boolean slugExists(String slug, Integer excludePostId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM posts WHERE slug = ?" + (excludePostId != null ? " AND id <> ?" : "");

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, slug);
            if (excludePostId != null) {
                preparedStatement.setInt(2, excludePostId);
            }

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    private String toLikeKeyword(String keyword) {
        return "%" + (keyword == null ? "" : keyword.trim().toLowerCase()) + "%";
    }

    private Post mapRow(ResultSet resultSet) throws SQLException {
        Post post = new Post();
        post.setId(resultSet.getInt("id"));
        post.setTitle(resultSet.getString("title"));
        post.setSlug(resultSet.getString("slug"));
        post.setSummary(resultSet.getString("summary"));
        post.setContent(resultSet.getString("content"));
        post.setStatus(resultSet.getString("status"));
        post.setCategoryId(resultSet.getInt("category_id"));
        post.setCategoryName(resultSet.getString("category_name"));
        post.setAuthorId(resultSet.getInt("author_id"));
        post.setAuthorUsername(resultSet.getString("author_username"));
        post.setCreatedAt(resultSet.getTimestamp("created_at"));
        post.setUpdatedAt(resultSet.getTimestamp("updated_at"));
        post.setPublishedAt(resultSet.getTimestamp("published_at"));
        return post;
    }
}
