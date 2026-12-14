package ru.ithub.crud.dao;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import ru.ithub.crud.model.Item;

import java.io.File;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.Assert.*;

public class ItemDaoTest {
    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    private String url;
    private ItemDao dao;
    private Item item;

    @Before
    public void setUp() throws SQLException {
        File file = new File(folder.getRoot(), "test-db");
        url = "jdbc:h2:file:" + file.getAbsolutePath();
        dao = new ItemDao(url);
        LocalDateTime date = LocalDateTime.of(2026, 9, 1, 10, 30);
        item = new Item(UUID.randomUUID(), "Практика", "Написать тесты", date, date);
    }

    @Test
    public void newDatabaseIsEmpty() throws SQLException {
        assertTrue(dao.findAll().isEmpty());
    }

    @Test
    public void dataIsSavedAfterReopeningDatabase() throws SQLException {
        dao.insert(item);
        ItemDao reopened = new ItemDao(url);
        Item saved = reopened.findAll().get(0);
        assertEquals(item.getId(), saved.getId());
        assertEquals(item.getName(), saved.getName());
        assertEquals(item.getDescription(), saved.getDescription());
        assertEquals(item.getCreatedAt(), saved.getCreatedAt());
        assertEquals(item.getUpdatedAt(), saved.getUpdatedAt());
    }

    @Test
    public void sameIdCannotBeInsertedTwice() throws SQLException {
        dao.insert(item);
        assertThrows(SQLException.class, () -> dao.insert(item));
        assertEquals(1, dao.findAll().size());
    }

    @Test
    public void updateKeepsIdAndCreationDate() throws SQLException {
        dao.insert(item);
        LocalDateTime later = item.getCreatedAt().plusDays(1);
        Item changed = new Item(item.getId(), "Проект", "Готово", later, later);
        assertTrue(dao.update(changed));

        Item saved = dao.findAll().get(0);
        assertEquals(item.getId(), saved.getId());
        assertEquals(item.getCreatedAt(), saved.getCreatedAt());
        assertEquals(later, saved.getUpdatedAt());
        assertEquals("Проект", saved.getName());
        assertEquals("Готово", saved.getDescription());
    }

    @Test
    public void deleteRemovesOnlySelectedItem() throws SQLException {
        dao.insert(item);
        Item second = new Item(UUID.randomUUID(), item.getName(), "", item.getCreatedAt(), item.getUpdatedAt());
        dao.insert(second);
        assertTrue(dao.delete(item.getId()));
        assertEquals(1, dao.findAll().size());
        assertEquals(second.getId(), dao.findAll().get(0).getId());
    }

    @Test
    public void missingItemCannotBeUpdatedOrDeleted() throws SQLException {
        assertFalse(dao.update(item));
        assertFalse(dao.delete(item.getId()));
    }
}
