package ru.ithub.crud.controller;

import ru.ithub.crud.model.Item;
import ru.ithub.crud.service.ItemService;
import ru.ithub.crud.view.ItemForm;
import ru.ithub.crud.view.MainWindow;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ItemController {
    private final ItemService service;
    private final MainWindow window;
    private List<Item> items = new ArrayList<>();
    private List<Item> currentPage = new ArrayList<>();
    private int page = 1;
    private boolean resetting;

    public ItemController(ItemService service, MainWindow window) {
        this.service = service;
        this.window = window;

        window.addButton.addActionListener(e -> openForm(null));
        window.editButton.addActionListener(e -> openForm(selectedItem()));
        window.deleteButton.addActionListener(e -> deleteItem());
        window.findButton.addActionListener(e -> search());
        window.searchField.addActionListener(e -> search());
        window.filterBox.addActionListener(e -> search());
        window.sortBox.addActionListener(e -> search());
        window.resetButton.addActionListener(e -> reset());

        window.previousButton.addActionListener(e -> {
            page--;
            showPage();
        });
        window.nextButton.addActionListener(e -> {
            page++;
            showPage();
        });

        window.table.getSelectionModel().addListSelectionListener(e -> {
            boolean selected = window.table.getSelectedRow() >= 0;
            window.enableActions(selected);
        });
        search();
    }

    private Item selectedItem() {
        int row = window.table.getSelectedRow();
        return currentPage.get(row);
    }

    private void reset() {
        // При сбросе оба списка вызывают событие выбора. Обновляем таблицу один раз.
        resetting = true;
        window.searchField.setText("");
        window.filterBox.setSelectedIndex(0);
        window.sortBox.setSelectedIndex(0);
        resetting = false;
        search();
    }

    private void search() {
        if (!resetting) {
            page = 1;
            reload();
        }
    }

    private void reload() {
        try {
            String filter = (String) window.filterBox.getSelectedItem();
            String sort = (String) window.sortBox.getSelectedItem();
            items = service.find(window.searchField.getText(), filter, sort);
        } catch (SQLException e) {
            items.clear();
            window.showError("Не удалось загрузить записи.\n" + e.getMessage());
        }
        showPage();
    }

    private void showPage() {
        int pages = service.pageCount(items.size());
        // После удаления последней записи на странице возвращаемся на предыдущую.
        page = Math.min(page, pages);
        currentPage = service.getPage(items, page);
        boolean filtered = !window.searchField.getText().isBlank() || window.filterBox.getSelectedIndex() != 0;
        window.showItems(currentPage, page, pages, items.size(), filtered);
    }

    private void openForm(Item item) {
        ItemForm form = new ItemForm(item);
        while (form.showDialog(window)) {
            String name = form.name.getText();
            String description = form.description.getText();
            try {
                if (item == null) {
                    service.create(name, description);
                    reset();
                } else {
                    service.update(item, name, description);
                    reload();
                }
                return;
            } catch (IllegalArgumentException e) {
                window.showError(e.getMessage());
            } catch (SQLException e) {
                window.showError("Не удалось сохранить запись.\n" + e.getMessage());
                reload();
                return;
            }
        }
    }

    private void deleteItem() {
        Item item = selectedItem();
        if (window.confirmDelete(item)) {
            try {
                service.delete(item.getId());
            } catch (SQLException e) {
                window.showError("Не удалось удалить запись.\n" + e.getMessage());
            }
            reload();
        }
    }
}
