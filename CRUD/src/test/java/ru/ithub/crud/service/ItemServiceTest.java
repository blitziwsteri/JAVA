package ru.ithub.crud.service;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import ru.ithub.crud.dao.ItemDao;
import ru.ithub.crud.model.Item;

import java.io.File;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.*;

public class ItemServiceTest {
    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    private ItemDao dao;
    private ItemService service;

    @Before
    public void setUp() throws SQLException {
        File file = new File(folder.getRoot(), "test-db");
        dao = new ItemDao("jdbc:h2:file:" + file.getAbsolutePath());
        service = new ItemService(dao);
    }

    @Test
    public void createSetsIdAndDates() throws SQLException {
        service.create("  Первая  ", "");
        Item item = dao.findAll().get(0);
        assertEquals("Первая", item.getName());
        assertNotNull(item.getId());
        assertNotNull(item.getCreatedAt());
        assertEquals(item.getCreatedAt(), item.getUpdatedAt());
    }

    @Test
    public void nameAndDescriptionLimitsAreAllowed() throws SQLException {
        service.create("АБВ", "");
        service.create("я".repeat(50), "б".repeat(255));
        assertEquals(2, dao.findAll().size());
    }

    @Test
    public void invalidNamesAreRejected() throws SQLException {
        assertThrows(IllegalArgumentException.class, () -> service.create("   ", ""));
        assertThrows(IllegalArgumentException.class, () -> service.create("  аб  ", ""));
        assertThrows(IllegalArgumentException.class, () -> service.create("я".repeat(51), ""));
        assertTrue(dao.findAll().isEmpty());
    }

    @Test
    public void longDescriptionIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.create("Тест", "а".repeat(256)));
    }

    @Test
    public void emojiCountsAsOneCharacter() throws SQLException {
        assertThrows(IllegalArgumentException.class, () -> service.create("🌊🌊", ""));
        service.create("🌊".repeat(50), "🐟".repeat(255));
        assertEquals("🐟".repeat(255), dao.findAll().get(0).getDescription());
    }

    @Test
    public void editChangesOnlyRequiredFields() throws SQLException {
        LocalDateTime date = LocalDateTime.of(2020, 1, 1, 0, 0);
        Item item = new Item(UUID.randomUUID(), "Старое", "", date, date);
        dao.insert(item);
        service.update(item, "  Новое  ", "Проверено");
        Item result = dao.findAll().get(0);

        assertEquals("Новое", result.getName());
        assertEquals("Проверено", result.getDescription());
        assertEquals(item.getId(), result.getId());
        assertEquals(date, result.getCreatedAt());
        assertTrue(result.getUpdatedAt().isAfter(date));
    }

    @Test
    public void invalidEditKeepsOldData() throws SQLException {
        service.create("Проект", "Начало");
        Item item = dao.findAll().get(0);
        assertThrows(IllegalArgumentException.class, () -> service.update(item, "Я", ""));
        assertEquals("Проект", dao.findAll().get(0).getName());
    }

    @Test
    public void deletedItemCannotBeChanged() throws SQLException {
        service.create("Удалить", "");
        Item item = dao.findAll().get(0);
        service.delete(item.getId());
        assertTrue(dao.findAll().isEmpty());
        assertThrows(SQLException.class, () -> service.update(item, "Снова", ""));
        assertThrows(SQLException.class, () -> service.delete(item.getId()));
    }

    @Test
    public void searchIgnoresCaseAndChecksBothFields() throws SQLException {
        service.create("Курс Java", "Колледж");
        service.create("Зачёт", "Записаться на курс");
        service.create("Книга", "Глава 2");
        assertEquals(2, service.find(" КУРС ", "Все записи", "Недавно изменённые").size());
        assertEquals(1, service.find("зачёт", "Все записи", "Недавно изменённые").size());
        assertTrue(service.find("Сессия", "Все записи", "Недавно изменённые").isEmpty());
    }

    @Test
    public void specialCharactersStayInText() throws SQLException {
        service.create("O'Brien", "100%_готово\nВторая строка");
        service.create("Задание", "");
        List<Item> result = service.find("%_", "Все записи", "Недавно изменённые");
        assertEquals(1, result.size());
        assertEquals("O'Brien", result.get(0).getName());
        assertEquals("100%_готово\nВторая строка", result.get(0).getDescription());
    }

    @Test
    public void filterWorksTogetherWithSearchAndSort() throws SQLException {
        service.create("Отчёт 1", "   ");
        service.create("Отчёт 2", "Готов");
        service.create("План", "Готов");
        List<Item> filled = service.find("отчёт", "С описанием", "Название А–Я");
        assertEquals(1, filled.size());
        assertEquals("Отчёт 2", filled.get(0).getName());
        List<Item> blank = service.find("", "Без описания", "Название А–Я");
        assertEquals(1, blank.size());
        assertEquals("Отчёт 1", blank.get(0).getName());
    }

    @Test
    public void sortByNameAndDates() throws SQLException {
        LocalDateTime first = LocalDateTime.of(2025, 1, 1, 0, 0);
        LocalDateTime second = first.plusDays(1);
        dao.insert(new Item(UUID.randomUUID(), "Яблоко", "", first, second.plusHours(1)));
        dao.insert(new Item(UUID.randomUUID(), "арбуз", "", second, second));
        assertEquals("арбуз", service.find("", "Все записи", "Название А–Я").get(0).getName());
        assertEquals("Яблоко", service.find("", "Все записи", "Название Я–А").get(0).getName());
        assertEquals("арбуз", service.find("", "Все записи", "Сначала новые").get(0).getName());
        assertEquals("Яблоко", service.find("", "Все записи", "Сначала старые").get(0).getName());
        assertEquals("Яблоко", service.find("", "Все записи", "Недавно изменённые").get(0).getName());
    }

    @Test
    public void sortUsesRussianAlphabet() throws SQLException {
        service.create("Журнал", "");
        service.create("ёлка", "");
        service.create("Ежевика", "");
        List<Item> result = service.find("", "Все записи", "Название А–Я");
        assertEquals("Ежевика", result.get(0).getName());
        assertEquals("ёлка", result.get(1).getName());
        assertEquals("Журнал", result.get(2).getName());
    }

    @Test
    public void emptyAndFullPages() {
        assertEquals(1, service.pageCount(0));
        assertTrue(service.getPage(new ArrayList<>(), 1).isEmpty());
        assertEquals(1, service.pageCount(10));
        assertEquals(2, service.pageCount(20));
        assertEquals(3, service.pageCount(21));
    }

    @Test
    public void lastPageHasRemainingItems() {
        List<Item> items = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        for (int i = 1; i <= 21; i++) {
            items.add(new Item(UUID.randomUUID(), "Запись " + i, "", now, now));
        }
        assertEquals(10, service.getPage(items, 1).size());
        assertEquals("Запись 11", service.getPage(items, 2).get(0).getName());
        assertEquals(1, service.getPage(items, 3).size());
        assertEquals("Запись 21", service.getPage(items, 3).get(0).getName());
    }
}
