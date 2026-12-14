package ru.ithub.crud.dao;

import ru.ithub.crud.model.Item;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ItemDao {
    private final String url;

    public ItemDao(String url) throws SQLException {
        this.url = url;
        createTable();
    }

    private void createTable() throws SQLException {
        // В H2 эмодзи может занимать две позиции. Число символов проверяет сервис.
        String sql = "CREATE TABLE IF NOT EXISTS items ("
                + "id UUID PRIMARY KEY, "
                + "name VARCHAR(100) NOT NULL, "
                + "description VARCHAR(510) NOT NULL, "
                + "created_at TIMESTAMP(9) NOT NULL, "
                + "updated_at TIMESTAMP(9) NOT NULL)";

        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    public void insert(Item item) throws SQLException {
        String sql = "INSERT INTO items (id, name, description, created_at, updated_at) VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, item.getId());
            statement.setString(2, item.getName());
            statement.setString(3, item.getDescription());
            statement.setObject(4, item.getCreatedAt());
            statement.setObject(5, item.getUpdatedAt());
            statement.executeUpdate();
        }
    }

    public List<Item> findAll() throws SQLException {
        List<Item> items = new ArrayList<>();
        String sql = "SELECT * FROM items ORDER BY updated_at DESC, id";

        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {
            while (result.next()) {
                Item item = new Item(
                        result.getObject("id", UUID.class),
                        result.getString("name"),
                        result.getString("description"),
                        result.getObject("created_at", LocalDateTime.class),
                        result.getObject("updated_at", LocalDateTime.class)
                );
                items.add(item);
            }
        }
        return items;
    }

    public boolean update(Item item) throws SQLException {
        String sql = "UPDATE items SET name = ?, description = ?, updated_at = ? WHERE id = ?";

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, item.getName());
            statement.setString(2, item.getDescription());
            statement.setObject(3, item.getUpdatedAt());
            statement.setObject(4, item.getId());
            return statement.executeUpdate() == 1;
        }
    }

    public boolean delete(UUID id) throws SQLException {
        String sql = "DELETE FROM items WHERE id = ?";

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, id);
            return statement.executeUpdate() == 1;
        }
    }
}
