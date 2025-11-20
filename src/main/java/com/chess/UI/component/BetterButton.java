package com.chess.UI.component;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Objects;

public class BetterButton extends JButton {
    private final String text;
    private int textX = 0;
    private String iconPath1 = null;
    private Image iconImage1;
    private String iconPath2 = null;
    private Image iconImage2;
    private boolean mouseHover = false;
    private final Runnable clickAction = () -> {};

    public BetterButton(String text, String iconPath1){
        this.text = text;
        this.iconPath1 = iconPath1;
        iconImage1 = Objects.requireNonNull(getImageIcon(iconPath1)).getImage();
        initBetterButton();
    }

    public BetterButton(String text, String iconPath1, int textX){
        this.text = text;
        this.textX = textX;
        this.iconPath1 = iconPath1;
        iconImage1 = Objects.requireNonNull(getImageIcon(iconPath1)).getImage();
        initBetterButton();
    }

    public BetterButton(String text, String iconPath1, String iconPath2){
        this.text = text;
        this.iconPath1 = iconPath1;
        iconImage1 = Objects.requireNonNull(getImageIcon(iconPath1)).getImage();
        this.iconPath2 = iconPath2;
        iconImage2 = Objects.requireNonNull(getImageIcon(iconPath2)).getImage();
        initBetterButton();
    }

    public BetterButton(String text){
        this.text = text;
        initBetterButton();
    }

    public void initBetterButton(){

        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                mouseHover = true;
                repaint();
            }
            @Override
            public void mouseExited(MouseEvent e) {
                mouseHover = false;
                repaint();
            }
            @Override
            public void mouseClicked(MouseEvent e) {
                clickAction.run();
            }
        });
    }

    @Override
    public void paintComponent(Graphics g){
        //改用更为强大的Graphics2D来绘制
        Graphics2D g2d = (Graphics2D) g.create();
        //抗锯齿
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        //清除JButton自带的边框绘制
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        //正式开始绘制按钮
        if(mouseHover){    //鼠标悬浮时，外边框高亮
            g2d.setColor(new Color(255, 244, 244));
            g2d.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
            g2d.setColor(new Color(244, 208, 170));
            g2d.fillRoundRect(2,2,getWidth()-4,getHeight()-4,10,10);
        }else {     //鼠标离开时，外边框恢复
            g2d.setColor(new Color(130, 90, 38));
            g2d.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
            g2d.setColor(new Color(249, 186, 114));
            g2d.fillRoundRect(2,2,getWidth()-4,getHeight()-4,10,10);
        }
        //写字
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("黑体", Font.BOLD, 30));
        //文字居中
        FontMetrics fm = g2d.getFontMetrics();
        if(textX == 0) textX = (getWidth() - fm.stringWidth(text)) / 2;
        int y = (getHeight() + fm.getAscent()) / 2;
        g2d.drawString(text, textX, y);
        //图标
        if(iconPath1 != null){
            g2d.drawImage(iconImage1,15,5,this);
        }
        if(iconPath2 != null){
            g2d.drawImage(iconImage2,510,5,this);
        }
    }

    private ImageIcon getImageIcon(String iconPath){
        java.net.URL resource = getClass().getResource(iconPath);
        if(resource == null) return null;
        ImageIcon imageIcon = new ImageIcon(resource);
        Image scaledImage = imageIcon.getImage().getScaledInstance(-1, 50, Image.SCALE_SMOOTH);
        return new ImageIcon(scaledImage);
    }
}
