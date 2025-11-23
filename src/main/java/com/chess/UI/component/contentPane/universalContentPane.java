package com.chess.UI.component.contentPane;

import javax.swing.*;
import java.awt.*;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;

public class universalContentPane extends JPanel {
    private final String text;
    private final int width;
    private final int height;
    private final int stripHeight;
    private ArrayList<Color> colorList;

    public enum Style{

    }

    public universalContentPane(Style style, String text, int width, int height, int stripHeight) {
        this.text = text;
        this.width = width;
        this.height = height;
        this.stripHeight = stripHeight;
        this.colorList = generateRandomWoodenColor(stripHeight, height);
    }

    @Override
    protected void paintComponent (Graphics g){
        //改用更为强大的Graphics2D来绘制
        Graphics2D g2d = (Graphics2D) g.create();
        //抗锯齿
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        if (text != null) {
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

    //生成木制桌面颜色数组
    public static ArrayList<Color> generateRandomWoodenColor (int stripeHeight, int height){
        ArrayList<Color> colorList = new ArrayList<>();
        for (int y = 0; y < height; y += stripeHeight) {
            // 为每块“木板”随机一点点颜色差异
            float factor = 0.9f + (float) Math.random() * 0.2f; // 0.9~1.1
            colorList.add(new Color(
                    (int) (220 * factor),
                    (int) (194 * factor),
                    (int) (131 * factor)
            ));
        }
        return colorList;
    }
}
