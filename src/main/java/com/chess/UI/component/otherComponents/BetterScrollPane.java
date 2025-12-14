package com.chess.UI.component.otherComponents;

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;

public class BetterScrollPane extends JScrollPane {
    private boolean hasBorder = true;
    public BetterScrollPane(JPanel listPanel) {
        super(listPanel);
        setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
        setOpaque(false);
        getViewport().setOpaque(false);
        getViewport().addChangeListener(_ -> repaint());
        setVerticalScrollBar(new JScrollBar(){
            @Override
            public void updateUI() {
                setUI(new BasicScrollBarUI() {
                    @Override
                    protected void configureScrollBarColors() {
                        this.thumbColor = new Color(120, 156, 248, 221);
                        this.trackColor = new Color(178, 178, 255, 135);
                    }
                    @Override
                    protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
                        setOpaque(false);
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setColor(thumbColor);
                        g2.fillRoundRect(thumbBounds.x, thumbBounds.y, thumbBounds.width, thumbBounds.height, 15, 15);
                        g2.dispose();
                    }
                    @Override
                    protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
                        setOpaque(false);
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setColor(trackColor);
                        g2.fillRoundRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height, 15, 15);
                        g2.dispose();
                    }
                    @Override
                    protected JButton createDecreaseButton(int orientation) {
                        JButton button = new JButton();
                        button.setPreferredSize(new Dimension(0, 0)); // 隐藏箭头
                        return button;
                    }
                    @Override
                    protected JButton createIncreaseButton(int orientation) {
                        JButton button = new JButton();
                        button.setPreferredSize(new Dimension(0, 0)); // 隐藏箭头
                        return button;
                    }
                });
            }
        });
        getVerticalScrollBar().setUnitIncrement(45);
    }

    public BetterScrollPane(JPanel listPanel, boolean hasBorder){
        this(listPanel);
        this.hasBorder = hasBorder;
    }

    @Override
    protected void paintComponent(Graphics g){
        Graphics2D g2 = (Graphics2D) g.create();
        //抗锯齿
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if(hasBorder){
            //画边框
            g2.setStroke(new BasicStroke(2f));
            g2.setColor(new Color(97, 58, 35));
            g2.drawRoundRect(2, 2, getWidth()-4, getHeight()-4, 10, 10);
        }
    }
}
