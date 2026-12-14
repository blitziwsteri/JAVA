package ru.ithub.crud;

import ru.ithub.crud.controller.ItemController;
import ru.ithub.crud.dao.ItemDao;
import ru.ithub.crud.service.ItemService;
import ru.ithub.crud.view.MainWindow;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                ItemDao dao = new ItemDao("jdbc:h2:~/crud-data/records");
                ItemService service = new ItemService(dao);
                MainWindow window = new MainWindow();
                new ItemController(service, window);
                window.setVisible(true);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,
                        "Не удалось открыть базу данных. Проверьте, не запущена ли вторая копия программы.\n"
                                + e.getMessage(), "Ошибка запуска", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
