package com.chess.UI.component.otherComponents;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

public class GameListItem extends JComponent {
    private final String gameID;
    private final String name;
    private final String gameMode;
    private final String time;
    private final String state;
    private boolean mouseOver = false;
    private Runnable clickAction = () -> {};

    private final JPopupMenu popupMenu = new JPopupMenu();

    public GameListItem(String gameID, String name, String gameMode, String time, String state) {
        this.gameID = gameID;
        this.name = name;
        this.gameMode = gameMode;
        this.time = time;
        this.state = state;
        this.setPreferredSize(new Dimension(0, 80));
        this.add(popupMenu);
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                mouseOver = true;
                GameListItem.this.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                mouseOver = false;
                GameListItem.this.repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if(e.getButton() == MouseEvent.BUTTON1)
                    clickAction.run();
                else if (e.getButton() == MouseEvent.BUTTON3)
                    popupMenu.show(GameListItem.this, e.getX(), e.getY());
            }
        });
    }

    public void setClickAction(Runnable clickAction){
        this.clickAction = clickAction;
    }

    public void configurePopupMenu(Consumer<JPopupMenu> consumer){
        consumer.accept(this.popupMenu);
    }

    @Override
    protected void paintComponent(Graphics g){
        //改用更为强大的Graphics2D来绘制
        Graphics2D g2d = (Graphics2D) g.create();
        //抗锯齿
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        if(mouseOver) {
            g2d.setColor(new Color(134, 166, 255, 127));
            g2d.fillRoundRect(5, 5, getWidth() - 10, getHeight() - 10, 10, 10);
        }
        g2d.setColor(hashColor(time.hashCode()));
        g2d.fillRoundRect(10, 25, 35, 35, 10, 10);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("黑体", Font.PLAIN, 22));
        g2d.drawString(gameID, getCenterX(g2d,10,35,gameID), 50);

        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("黑体", Font.PLAIN, 22));
        g2d.drawString(name, 60, 35);

        g2d.setColor(new Color(14, 9, 41));
        g2d.setFont(new Font("黑体", Font.PLAIN, 15));
        g2d.drawString(gameMode, 270, 30);

        g2d.setFont(new Font("黑体", Font.PLAIN, 15));
        g2d.setColor(Color.BLACK);
        g2d.drawString(time, 55, 60);

        g2d.setColor(new Color(155, 115, 254));
        g2d.setFont(new Font("黑体", Font.BOLD, 20));
        g2d.drawString(state, 250, 60);

        g2d.setStroke(new BasicStroke(0.5f));
        g2d.setColor(new Color(33, 23, 10, 255));
        g2d.drawRoundRect(5, 5, getWidth() - 10, getHeight() - 10, 10, 10);
    }

    /**
     * 根据哈希值随机选择一个颜色
     * @return 颜色
     */
    private Color hashColor(int hashCode){
        Color[] colors = {Color.PINK, Color.ORANGE, new Color(0, 201, 87), new Color(160, 102, 211),
                        new Color(134, 166, 255), new Color(221, 160, 221), new Color(51, 161, 210),
                        new Color(255, 227, 50), new Color(252, 230, 201), new Color(203, 189, 225),
                        new Color(180, 255, 149), new Color(217, 255, 0), new Color(244, 159, 105)};
        int index = Math.abs(hashCode) % colors.length;
        return colors[index];
    }

    private int getCenterX(Graphics gr, int start, int containerWidth, String text){
        return start + (containerWidth - gr.getFontMetrics().stringWidth(text)) / 2;
    }
}
