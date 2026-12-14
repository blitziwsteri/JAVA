package ru.ithub.crud.view;

import ru.ithub.crud.model.Item;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class MainWindow extends JFrame {
    private static final Color NAVY = new Color(28, 47, 76);
    private static final Color BLUE = new Color(36, 91, 187);
    private static final Color LIGHT = new Color(233, 239, 248);

    public final JButton addButton = button("+  Добавить запись", new Color(113, 226, 200), NAVY);
    public final JButton editButton = button("Изменить", BLUE, Color.WHITE);
    public final JButton deleteButton = button("Удалить", new Color(255, 236, 237), new Color(165, 36, 55));
    public final JButton findButton = button("Найти", BLUE, Color.WHITE);
    public final JButton resetButton = button("Сбросить", LIGHT, NAVY);
    public final JButton previousButton = button("Назад", LIGHT, NAVY);
    public final JButton nextButton = button("Далее", LIGHT, NAVY);

    public final JTextField searchField = new JTextField();
    public final JComboBox<String> filterBox = new JComboBox<>(new String[]{
            "Все записи", "С описанием", "Без описания"
    });
    public final JComboBox<String> sortBox = new JComboBox<>(new String[]{
            "Недавно изменённые", "Сначала новые", "Сначала старые", "Название А–Я", "Название Я–А"
    });

    private final String[] columns = {"Название", "Описание", "Создано", "Изменено"};
    private final DefaultTableModel model = new DefaultTableModel(columns, 0);
    public final JTable table = new JTable(model);
    private final JScrollPane scroll = new JScrollPane(table);
    private final JLabel empty = new JLabel("", SwingConstants.CENTER);
    private final JLabel counter = new JLabel();
    private final JLabel pageInfo = new JLabel();

    public MainWindow() {
        super("Реестр записей");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(870, 520));
        setSize(1010, 695);
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(findButton);

        add(createHeader(), BorderLayout.NORTH);
        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        content.add(createToolbar(), BorderLayout.NORTH);
        setupTable();
        content.add(scroll, BorderLayout.CENTER);
        content.add(createFooter(), BorderLayout.SOUTH);
        add(content, BorderLayout.CENTER);
    }

    private JButton button(String text, Color background, Color foreground) {
        JButton button = new JButton(text);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JPanel createHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(NAVY);
        panel.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        JLabel title = new JLabel("Реестр записей");
        title.setFont(new Font("SansSerif", Font.BOLD, 25));
        title.setForeground(Color.WHITE);
        panel.add(title, BorderLayout.WEST);
        panel.add(addButton, BorderLayout.EAST);
        return panel;
    }

    private JPanel field(String label, JComponent input) {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setOpaque(false);
        JLabel title = new JLabel(label);
        title.setLabelFor(input);
        title.setForeground(NAVY);
        panel.add(title, BorderLayout.NORTH);
        if (input instanceof JComboBox) {
            input.setFont(new Font("SansSerif", Font.PLAIN, 14));
            input.setBackground(Color.WHITE);
        }
        panel.add(input, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createToolbar() {
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);
        JPanel searchBox = new JPanel(new BorderLayout(6, 0));
        searchBox.setOpaque(false);
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        searchField.setMargin(new Insets(0, 7, 0, 7));
        searchBox.add(searchField, BorderLayout.CENTER);
        searchBox.add(findButton, BorderLayout.EAST);
        toolbar.add(field("Поиск по названию или описанию", searchBox), BorderLayout.CENTER);

        JPanel options = new JPanel(new GridLayout(1, 2, 12, 0));
        options.setOpaque(false);
        options.add(field("Фильтр", filterBox));
        options.add(field("Сортировка", sortBox));
        JPanel right = new JPanel(new BorderLayout(12, 0));
        right.setOpaque(false);
        right.add(options, BorderLayout.CENTER);
        right.add(field(" ", resetButton), BorderLayout.EAST);
        toolbar.add(right, BorderLayout.EAST);
        return toolbar;
    }

    private void setupTable() {
        table.setDefaultEditor(Object.class, null);
        // Показываем введённый текст буквально, даже если он начинается с <html>.
        JComponent cell = (JComponent) table.getDefaultRenderer(Object.class);
        cell.putClientProperty("html.disable", true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(36);
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.setForeground(NAVY);
        table.setGridColor(LIGHT);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(12, 1));
        table.setSelectionBackground(new Color(213, 230, 255));
        table.setSelectionForeground(NAVY);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        table.getTableHeader().setBackground(LIGHT);
        table.getTableHeader().setForeground(NAVY);
        int[] widths = {215, 365, 175, 175};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        table.getColumnModel().getColumn(2).setMinWidth(155);
        table.getColumnModel().getColumn(3).setMinWidth(155);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(211, 221, 235)));
        empty.setForeground(new Color(79, 99, 127));
        empty.setFont(new Font("SansSerif", Font.PLAIN, 16));
    }

    private JPanel createFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        actions.setOpaque(false);
        actions.add(editButton);
        actions.add(deleteButton);
        footer.add(actions, BorderLayout.WEST);

        JPanel pages = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pages.setOpaque(false);
        pages.add(counter);
        pages.add(previousButton);
        pages.add(pageInfo);
        pages.add(nextButton);
        footer.add(pages, BorderLayout.EAST);
        return footer;
    }

    public void showItems(List<Item> items, int page, int pages, int total, boolean filtered) {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");
        model.setRowCount(0);
        for (Item item : items) {
            String description = item.getDescription().replace('\n', ' ');
            model.addRow(new Object[]{item.getName(), description,
                    item.getCreatedAt().format(format), item.getUpdatedAt().format(format)});
        }

        if (items.isEmpty()) {
            empty.setText(filtered ? "Ничего не найдено. Измените поиск или фильтр."
                    : "Записей пока нет. Нажмите «Добавить запись», чтобы создать первую.");
            scroll.setViewportView(empty);
        } else {
            scroll.setViewportView(table);
            table.scrollRectToVisible(table.getCellRect(0, 0, true));
        }
        enableActions(false);
        previousButton.setEnabled(page > 1);
        nextButton.setEnabled(page < pages);
        counter.setText("Всего: " + total + "   ");
        pageInfo.setText(page + " из " + pages);
    }

    public void enableActions(boolean selected) {
        editButton.setEnabled(selected);
        deleteButton.setEnabled(selected);
        editButton.setBackground(selected ? BLUE : LIGHT);
    }

    public boolean confirmDelete(Item item) {
        int answer = JOptionPane.showOptionDialog(this,
                "Удалить запись «" + item.getName() + "»?", "Подтверждение удаления",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE, null,
                new String[]{"Удалить", "Отмена"}, "Отмена");
        return answer == 0;
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }
}
