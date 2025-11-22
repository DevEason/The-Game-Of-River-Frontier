package com.chess.UI.component.otherComponents;

import javax.swing.*;
import java.awt.*;

public class BetterTextField extends JTextField {
    public BetterTextField() {
        setBorder(null); // 去掉默认边框
        setOpaque(false);// 去掉默认背景
        setFont(new Font("微软雅黑", Font.PLAIN, 22)); // 设置字体和大小
        setForeground(Color.BLACK);                    // 设置文字颜色
        setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10)); // 左内边距 8px
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        //抗锯齿
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        //画背景和边框
        g2.setColor(new Color(159, 180, 252));
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
        g2.setColor(new Color(83, 118, 254));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 10, 10);

        super.paintComponent(g2);
    }
}
