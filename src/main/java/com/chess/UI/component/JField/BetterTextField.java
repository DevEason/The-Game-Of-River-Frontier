package com.chess.UI.component.JField;

import javax.swing.*;
import java.awt.*;

public class BetterTextField extends JTextField {
    private final boolean isTransParent;
    //private BufferedImage parentSnapshot;

    public BetterTextField(boolean isTransParent) {
        this.isTransParent = isTransParent;
        setFont(new Font("微软雅黑", Font.PLAIN, 22)); // 设置字体和大小
        setOpaque(false);// 去掉默认背景
        setForeground(Color.BLACK);                    // 设置文字颜色
        setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10)); // 左内边距 8px
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        //抗锯齿
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        //画背景和边框
        g2.setStroke(new BasicStroke(2f));
        if (isTransParent) {
            //设置组件为透明背景时，只能投射父容器的相应位置图像，而且只能用截图
            //避免重复创建BufferImage导致栈溢出
//            if (parentSnapshot == null) {
//                Component p = getParent();
//                parentSnapshot = new BufferedImage(
//                        p.getWidth(), p.getHeight(), BufferedImage.TYPE_INT_ARGB);
//                Graphics2D pg = parentSnapshot.createGraphics();
//                p.paint(pg);
//                pg.dispose();
//            }else {
//                g2.drawImage(parentSnapshot, -getX(), -getY(), null);
//            }
            setOpaque(false);
            g2.setColor(new Color(97, 58, 35));
            g2.drawRoundRect(2, 2, getWidth()-4, getHeight()-4, 10, 10);
        }else {
            g2.setColor(new Color(159, 180, 252));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.setColor(new Color(83, 118, 254));
            g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 10, 10);
        }
        super.paintComponent(g2);
        g2.dispose();
    }
}
