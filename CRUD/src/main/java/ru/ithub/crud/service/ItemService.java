package ru.ithub.crud.service;

import ru.ithub.crud.dao.ItemDao;
import ru.ithub.crud.model.Item;

import java.sql.SQLException;
import java.text.Collator;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class ItemService {
    public static final int PAGE_SIZE = 10;
    private final ItemDao dao;

    public ItemService(ItemDao dao) {
        this.dao = dao;
    }

    private void validate(String name, String description) {
        int length = name.codePointCount(0, name.length());
        if (length < 3 || length > 50) {
            throw new IllegalArgumentException("Введите название длиной от 3 до 50 символов.");
        }
        if (description.codePointCount(0, description.length()) > 255) {
            throw new IllegalArgumentException("В описании должно быть не больше 255 символов.");
        }
    }

    public void create(String name, String description) throws SQLException {
        name = name.strip();
        validate(name, description);

        LocalDateTime now = LocalDateTime.now();
        Item item = new Item(UUID.randomUUID(), name, description, now, now);
        dao.insert(item);
    }

    public void update(Item oldItem, String name, String description) throws SQLException {
        name = name.strip();
        validate(name, description);

        Item item = new Item(oldItem.getId(), name, description, oldItem.getCreatedAt(), LocalDateTime.now());
        if (!dao.update(item)) {
            throw new SQLException("Эта запись уже удалена.");
        }
    }

    public void delete(UUID id) throws SQLException {
        if (!dao.delete(id)) {
            throw new SQLException("Эта запись уже удалена.");
        }
    }

    public List<Item> find(String search, String filter, String sort) throws SQLException {
        String text = search.strip().toLowerCase(Locale.ROOT);
        List<Item> items = new ArrayList<>();

        for (Item item : dao.findAll()) {
            String name = item.getName().toLowerCase(Locale.ROOT);
            String description = item.getDescription().toLowerCase(Locale.ROOT);
            if (!name.contains(text) && !description.contains(text)) {
                continue;
            }

            if (filter.equals("С описанием") && description.isBlank()) {
                continue;
            }
            if (filter.equals("Без описания") && !description.isBlank()) {
                continue;
            }
            items.add(item);
        }

        // Сравниваем русские названия без учёта регистра.
        Collator alphabet = Collator.getInstance(Locale.forLanguageTag("ru"));
        alphabet.setStrength(Collator.SECONDARY);
        // По умолчанию DAO уже вернул записи по дате изменения.
        switch (sort) {
            case "Название А–Я":
                items.sort(Comparator.comparing(Item::getName, alphabet));
                break;
            case "Название Я–А":
                items.sort(Comparator.comparing(Item::getName, alphabet).reversed());
                break;
            case "Сначала новые":
                items.sort(Comparator.comparing(Item::getCreatedAt).reversed());
                break;
            case "Сначала старые":
                items.sort(Comparator.comparing(Item::getCreatedAt));
                break;
        }
        return items;
    }

    public int pageCount(int total) {
        if (total == 0) {
            return 1;
        }
        return (total + PAGE_SIZE - 1) / PAGE_SIZE;
    }

    public List<Item> getPage(List<Item> items, int page) {
        // Страницы считаем с единицы, индексы списка с нуля.
        int start = (page - 1) * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, items.size());
        return items.subList(start, end);
    }
}
