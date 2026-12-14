package ru.ithub.crud.view;

import ru.ithub.crud.model.Item;

import javax.swing.*;
import java.awt.*;

public class ItemForm {
    public final JTextField name = new JTextField(32);
    public final JTextArea description = new JTextArea(6, 32);
    private final JPanel panel = new JPanel();
    private final String title;

    public ItemForm(Item item) {
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        name.setFont(new Font("SansSerif", Font.PLAIN, 14));
        name.setMargin(new Insets(4, 6, 4, 6));
        description.setFont(name.getFont());
        description.setMargin(new Insets(4, 6, 4, 6));
        description.setLineWrap(true);
        description.setWrapStyleWord(true);

        if (item == null) {
            title = "Новая запись";
        } else {
            title = "Изменение записи";
            name.setText(item.getName());
            description.setText(item.getDescription());
            JTextField id = new JTextField(item.getId().toString());
            id.setEditable(false);
            panel.add(new JLabel("Идентификатор (UUID)"));
            panel.add(id);
            panel.add(Box.createVerticalStrut(12));
        }

        panel.add(new JLabel("Название (от 3 до 50 символов)"));
        panel.add(name);
        panel.add(Box.createVerticalStrut(12));
        panel.add(new JLabel("Описание (до 255 символов)"));
        panel.add(new JScrollPane(description));
    }

    public boolean showDialog(JFrame owner) {
        SwingUtilities.invokeLater(() -> name.requestFocusInWindow());
        int answer = JOptionPane.showOptionDialog(owner, panel, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, null,
                new String[]{"Сохранить", "Отмена"}, "Сохранить");
        return answer == 0;
    }
}
