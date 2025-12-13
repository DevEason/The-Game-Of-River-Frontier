package com.chess.UI.component.otherComponents;

import javax.swing.*;
import javax.swing.plaf.basic.BasicComboBoxUI;
import java.awt.*;

public class BetterComboBox<E> extends JComboBox<E> {

    public BetterComboBox(E[] items) {
        super(items);
        initUI();
    }

    private void initUI() {
        setFont(new Font("黑体", Font.PLAIN, 18));
        setForeground(Color.BLACK);
        setBackground(new Color(228, 236, 251));
        setFocusable(false);
        setBorder(BorderFactory.createLineBorder(new Color(180, 180, 180), 1, true));

        setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setHorizontalAlignment(CENTER);
                label.setFont(new Font("黑体", Font.PLAIN, 18));
                if (isSelected) {
                    label.setBackground(new Color(184, 210, 255));
                    label.setForeground(Color.BLACK);
                } else {
                    label.setBackground(Color.WHITE);
                    label.setForeground(Color.DARK_GRAY);
                }
                return label;
            }
        });

        setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton button = new JButton("▼");
                button.setBorder(BorderFactory.createEmptyBorder());
                button.setBackground(new Color(205, 221, 249, 198));
                button.setFocusable(false);
                return button;
            }
        });
    }
}