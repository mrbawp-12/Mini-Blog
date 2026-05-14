package database;

import model.Category;
import database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoryDB {
    public List<Category> findAll() throws SQLException {
        List<Category> categories = new ArrayList<>();
        String sql = "Select id, name, slug, description, created_at from categories order by name asc";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {
            while (resultSet.next()) {
                Category category = new Category();
                category.setId(resultSet.getInt("id"));
                category.setName(resultSet.getString("name"));
                category.setSlug(resultSet.getString("slug"));
                category.setDescription(resultSet.getString("description"));
                category.setCreatedAt(resultSet.getTimestamp("created_at"));
                categories.add(category);
            }
        }

        return categories;
    }
}