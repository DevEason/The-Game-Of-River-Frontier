package com.chess.UI.component.contentPane;

import javax.swing.*;
import java.awt.*;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;

public class AccountContentPane extends JPanel {
    private static final int stripeHeight = 1;
    private static final int boardHeight = 700;
    private final ArrayList<Color> colorList = universalContentPane.generateRandomWoodenColor(stripeHeight,boardHeight);

    @Override
    public void paintComponent(Graphics g){
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        //抗锯齿
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        // 画木板背景
        int index = 0;
        for (int y = 0; y < boardHeight; y += stripeHeight) {
            g2d.setColor(colorList.get(index++));
            g2d.fillRect(0, y, 500, stripeHeight);
        }
        //画text字样
        Font font = new Font("黑体", Font.BOLD, 40);
        GlyphVector gv = font.createGlyphVector(g2d.getFontRenderContext(), "账户");
        Shape textShape = gv.getOutline();

        // 调整位置
        Rectangle2D bounds = textShape.getBounds2D();
        double x = (getWidth() - bounds.getWidth()) / 2 - bounds.getX();
        AffineTransform at = AffineTransform.getTranslateInstance(x, 75);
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
