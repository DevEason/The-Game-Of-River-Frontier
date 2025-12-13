package com.chess.UI.component.button;

import com.chess.Game.Data;
import com.chess.UI.service.GameService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Objects;

public class BetterButton extends JButton {
    private final String text;
    private String toolTip1 = null;
    private String toolTip2 = null;
    private int textX = 0;
    private int fontSize = 30;
    private Color textColor = Color.BLACK;
    private int ImageHeight = 50;
    private int iconX = 0;
    private String iconPath1 = null;
    private Image iconImage1;
    private String iconPath2 = null;
    private Image iconImage2;
    private boolean mouseHover = false;
    private boolean selected = false;

    public BetterButton(String text, String iconPath1){
        this.text = text;
        this.iconPath1 = iconPath1;
        iconImage1 = Objects.requireNonNull(getImageIcon(iconPath1)).getImage();
        initBetterButton();
    }

    public BetterButton(String text, int fontSize, int textX, String iconPath1, int imageHeight){
        this.text = text;
        this.fontSize = fontSize;
        this.textX = textX;
        this.iconPath1 = iconPath1;
        this.ImageHeight = imageHeight;
        iconImage1 = Objects.requireNonNull(getImageIcon(iconPath1)).getImage();
        initBetterButton();
    }

    public BetterButton(String text, String iconPath1, String toolTip1){
        this.text = text;
        this.toolTip1 = toolTip1;
        this.iconPath1 = iconPath1;
        if(this.text == null) ImageHeight = 50;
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

    public BetterButton(String text, String iconPath1, int textX, int iconX){
        this.text = text;
        this.textX = textX;
        this.iconPath1 = iconPath1;
        this.iconX = iconX;
        iconImage1 = Objects.requireNonNull(getImageIcon(iconPath1)).getImage();
        initBetterButton();
    }

    public BetterButton(String text, String iconPath1, String iconPath2, String toolTip1, String toolTip2){
        this.text = text;
        this.toolTip1 = toolTip1;
        this.toolTip2 = toolTip2;
        if(this.text == null) ImageHeight = 50;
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

    public BetterButton(String text, Color color){
        this.text = text;
        this.textColor = color;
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
                selected = !selected;
                repaint();
            }
        });
        if(toolTip1 != null || toolTip2 != null) createToolTip();
    }

    @Override
    public void paintComponent(Graphics g){
        //改用更为强大的Graphics2D来绘制
        Graphics2D g2d = (Graphics2D) g.create();
        //抗锯齿
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        //清除JButton自带的边框绘制
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        //正式开始绘制按钮
        //首先是有文字的情况
        if (text != null) {
            if(mouseHover){    //鼠标悬浮时，外边框高亮
                g2d.setColor(new Color(255, 244, 244));
                g2d.setStroke(new BasicStroke(2f));
                g2d.drawRoundRect(1,1,getWidth()-2,getHeight()-2,10,10);
                g2d.setColor(new Color(244, 208, 170, Data.data.accountInfo.buttonAlpha));
                g2d.fillRoundRect(2,2,getWidth()-4,getHeight()-4,10,10);
            }else {     //鼠标离开时，外边框恢复
                g2d.setColor(new Color(130, 90, 38));
                g2d.setStroke(new BasicStroke(2f));
                g2d.drawRoundRect(1,1,getWidth()-2,getHeight()-2,10,10);
                g2d.setColor(new Color(249, 186, 114, Data.data.accountInfo.buttonAlpha));
                g2d.fillRoundRect(2,2,getWidth()-4,getHeight()-4,10,10);
            }
            //取字
            g2d.setColor(textColor);
            g2d.setFont(new Font("黑体", Font.BOLD, fontSize));
            //文字居中
            FontMetrics fm = g2d.getFontMetrics();
            if (textX == 0) textX = (getWidth() - fm.stringWidth(text)) / 2;
            int y = (getHeight() + fm.getAscent()) / 2;
            g2d.drawString(text, textX, y);
            //图标
            if(iconX == 0) iconX = 15;
            if (iconPath1 != null) {
                g2d.drawImage(iconImage1, iconX, (getHeight() - ImageHeight) / 2, this);
            }
            if (iconPath2 != null) {
                g2d.drawImage(iconImage2, 510, (getHeight() - ImageHeight) / 2, this);
            }
        }
        //其次是纯图标的情况
        else {
            if(iconX == 0) iconX = -1;
            g2d.drawImage(iconImage1, iconX, -1, this);
            if(iconPath1.equals("/image/display.png") && iconPath2.equals("/image/pause.png")){
                if(GameService.display) g2d.drawImage(iconImage2, iconX, -1, this);
                else g2d.drawImage(iconImage1, iconX, -1, this);
            }
            //鼠标悬停时添加半透明蒙版
            if(mouseHover &&
                    !((iconPath1.equals("/image/first.png") ||
                    iconPath1.equals("/image/previous.png")) &&
                    GameService.currentStep == 0) &&
                    !((iconPath1.equals("/image/last.png") ||
                    iconPath1.equals("/image/next.png")) &&
                    GameService.currentStep == GameService.totalSteps)){
                g2d.setColor(new Color(255, 255, 255, 129));
                g2d.fillRoundRect(2,2,getWidth()-2,getHeight()-6,10,10);
            }
            if(toolTip1 != null && toolTip2 != null) {
                if(selected) setToolTipText(toolTip1);
                else setToolTipText(toolTip2);
            }
            if(toolTip1 != null && toolTip2 == null){
                setToolTipText(toolTip1);
            }
            if((iconPath1.equals("/image/first.png") ||
                    iconPath1.equals("/image/previous.png")) &&
                    GameService.currentStep == 0){
                g2d.setColor(new Color(255, 255, 255, 189));
                g2d.fillRoundRect(2,2,getWidth()-2,getHeight()-6,10,10);
                setToolTipText("当前已是第一步");
            }
            if((iconPath1.equals("/image/last.png") ||
                    iconPath1.equals("/image/next.png")) &&
                    GameService.currentStep == GameService.totalSteps){
                g2d.setColor(new Color(255, 255, 255, 189));
                g2d.fillRoundRect(2,2,getWidth()-2,getHeight()-6,10,10);
                setToolTipText("当前已是最后一步");
            }
        }
    }

    private ImageIcon getImageIcon(String iconPath){
        java.net.URL resource = getClass().getResource(iconPath);
        if(resource == null) return null;
        ImageIcon imageIcon = new ImageIcon(resource);
        Image scaledImage = imageIcon.getImage().getScaledInstance(-1, ImageHeight, Image.SCALE_SMOOTH);
        return new ImageIcon(scaledImage);
    }
}
