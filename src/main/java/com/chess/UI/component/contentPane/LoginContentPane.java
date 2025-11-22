package com.chess.UI.component.contentPane;

import javax.swing.*;
import java.awt.*;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;

public class LoginContentPane extends JPanel {
    private final String text;
    private final int sideLength;
    public LoginContentPane(String text, int sideLength){
        this.text = text;
        this.sideLength = sideLength;
    }

    @Override
    public void paintComponent(Graphics g){
        Graphics2D g2d = (Graphics2D) g;
        //抗锯齿，至关重要
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        // 画背景：从上到下颜色渐变
        GradientPaint gp = new GradientPaint(
                0, 0, new Color(143, 175, 254),      // 起始颜色（顶部）
                0, getHeight(), new Color(99, 132, 255) // 结束颜色（底部）
        );
        g2d.setPaint(gp);
        g2d.fillRect(0, 0, getWidth(), getHeight());

        //画方格
        g2d.setColor(Color.white);
        //画横线
        for (int i = 1; i <= getHeight()/sideLength; i++) {
            int y = sideLength * i;
            g2d.drawLine(0,y,getWidth(),y);
        }
        //画竖线
        for (int i = 1; i <= getWidth()/sideLength; i++) {
            int x = sideLength * i;
            g2d.drawLine(x,0,x,getHeight());
        }

        if(text != null){
            //画text字样
            Font font = new Font("黑体", Font.BOLD, 40);
            GlyphVector gv = font.createGlyphVector(g2d.getFontRenderContext(), text);
            Shape textShape = gv.getOutline();

            // 调整位置
            Rectangle2D bounds = textShape.getBounds2D();
            double x = (getWidth() - bounds.getWidth()) / 2 - bounds.getX();
            AffineTransform at = AffineTransform.getTranslateInstance(x, getHeight() * 0.2);
            Shape centeredText = at.createTransformedShape(textShape);

            // 先画描边再填充
            // 描边
            g2d.setStroke(new BasicStroke(4.5f));//粗细
            g2d.setColor(new Color(97, 73, 36));
            g2d.draw(centeredText);

            // 内部填色
            g2d.setColor(new Color(255, 230, 120));
            g2d.fill(centeredText);
        }
    }
}
