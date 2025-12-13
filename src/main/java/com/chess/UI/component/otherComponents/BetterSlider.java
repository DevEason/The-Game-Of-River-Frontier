package com.chess.UI.component.otherComponents;

import com.chess.Game.Data;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class BetterSlider extends JSlider {

    private final int min;
    private final int max;
    private int value;
    private int viewHeight;

    public BetterSlider(int min, int max, int value) {
        this.min = min;
        this.max = max;
        this.value = value;
        setOpaque(false);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                updateValue(e.getY());
            }
        });
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                updateValue(e.getY());
            }
        });
    }

    @Override
    public void doLayout(){
        super.doLayout();
        int h = getHeight() - 4;
        if (h <= 0) return;
        double ratio = (value - min) / (double) (max - min);
        viewHeight = (int) Math.round(ratio * h);
    }

    private void updateValue(int mouseY) {
        int h = getHeight() - 4;
        if (h > 0){
            int y = Math.max(2, Math.min(mouseY, getHeight() - 2)); // 限制在内边距内
            int filled = getHeight() - 2 - y;                       // 从底部开始填充的高度

            double ratio = filled / (double) h;
            int newValue = min + (int) Math.round(ratio * (max - min));

            // clamp
            newValue = Math.max(min, Math.min(max, newValue));

            value = newValue;
            viewHeight = (int) Math.round(ratio * h);
            repaint();
        }
    }

    public int getValue() {
        return value;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        //背景
        g2.setColor(new Color(217, 226, 251, Data.data.accountInfo.sliderAlpha));
        g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 20, 20);
        g2.setColor(new Color(122, 130, 255, 255));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 20, 20);

        //滑动条
        g2.setColor(new Color(115, 152, 246, Data.data.accountInfo.sliderAlpha));
        g2.fillRoundRect(2, getHeight() - viewHeight - 2, getWidth() - 4, viewHeight, 20, 20);

        //数值
        g2.setFont(new Font("黑体", Font.BOLD, 25));
        FontMetrics fm = g2.getFontMetrics();
        if(viewHeight < fm.getHeight()){
            g2.setColor(new Color(115, 152, 246));
            g2.drawString(String.valueOf(value), (getWidth() - fm.stringWidth(String.valueOf(value))) / 2,
                    (getHeight() - viewHeight) - fm.getAscent() / 2);
        }else{
            g2.setColor(Color.WHITE);
            g2.drawString(String.valueOf(value), (getWidth() - fm.stringWidth(String.valueOf(value))) / 2,
                    ((getHeight() - viewHeight - 2) + (viewHeight - (fm.getDescent() - fm.getAscent())) / 2));
        }

        g2.dispose();
    }
}