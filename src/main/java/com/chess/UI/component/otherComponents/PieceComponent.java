package com.chess.UI.component.otherComponents;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * 每一个棋子组件的模板
 */
public class PieceComponent extends JComponent {
    String text;
    private boolean isHover = false;
    private boolean isSelected = false;
    public PieceComponent(String text){
        this.text = text;
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHover = !isHover;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                isHover = !isHover;
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                isSelected = !isSelected;
            }
        });
    }

    @Override
    public void paintComponent(Graphics g){
        Graphics2D g2d = (Graphics2D) g;
        //抗锯齿
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        //绘制带高光和阴影的立体圆形棋子
            int diameter = Math.min(getWidth(), getHeight()) - 8;
            int x = (getWidth() - diameter) / 2;
            int y = (getHeight() - diameter) / 2;

            // 背景透明处理
            g2d.setComposite(AlphaComposite.SrcOver);

            // 1. 投影（棋子下方偏移一点的暗椭圆）
            int shadowHeight = (int) (diameter * 0.18);
            int shadowWidth = (int) (diameter * 0.9);
            int shadowX = getWidth() / 2 - shadowWidth / 2;
            int shadowY = y + diameter - shadowHeight / 2;
            g2d.setColor(new Color(0, 0, 0, 70));
            g2d.fillOval(shadowX, shadowY, shadowWidth, shadowHeight);

            // 2. 棋子基色（稍微偏暖的象牙色）
            Color baseColor = new Color(245, 230, 196);
            Color edgeDark = new Color(210, 185, 145);
            Color highlight = new Color(255, 255, 255, 220);

            // 3. 使用径向渐变模拟立体感
            float cx = getWidth() / 2f;
            float cy = y + diameter * 0.35f; // 高光偏上
            float radius = diameter / 2f;
            RadialGradientPaint bodyPaint = new RadialGradientPaint(
                new Point((int) cx, (int) cy),
                radius,
                new float[]{0f, 0.55f, 1f},
                new Color[]{
                    highlight,          // 最亮
                    baseColor,          // 中间肉色
                    edgeDark            // 边缘略暗
                }
            );
            g2d.setPaint(bodyPaint);
            g2d.fillOval(x, y, diameter, diameter);

            // 4. 外圈描边（深色木纹边）
            g2d.setStroke(new BasicStroke(3f));
            g2d.setColor(new Color(140, 110, 80));
            g2d.drawOval(x, y, diameter, diameter);

            // 5. 内圈描边（稍细一点，增加层次）
            int innerMargin = 6;
            g2d.setStroke(new BasicStroke(2f));
            g2d.drawOval(x + innerMargin, y + innerMargin,
                    diameter - innerMargin * 2, diameter - innerMargin * 2);

            // 6. 上方高光弧（玻璃质感）
            Shape oldClip = g2d.getClip();
            g2d.setClip(new java.awt.geom.Ellipse2D.Double(x, y, diameter, diameter));
            g2d.setPaint(new GradientPaint(
                    x, y,
                    new Color(255, 255, 255, 160),
                    x, y + diameter / 2f,
                    new Color(255, 255, 255, 0)
            ));
            int highlightHeight = (int) (diameter * 0.55);
            g2d.fillOval(x + diameter / 8, y,
                    (int) (diameter * 0.75), highlightHeight);
            g2d.setClip(oldClip);

            // 7. 绘制棋子文字（略带阴影）
            Font font = getFont().deriveFont(Font.BOLD, diameter * 0.6f);
            g2d.setFont(font);
            FontMetrics fm = g2d.getFontMetrics();
            int textWidth = fm.stringWidth(text);
            int textAscent = fm.getAscent();
            int textX = getWidth() / 2 - textWidth / 2;
            int textY = getHeight() / 2 + textAscent / 2 - 2;

            // 文字阴影
            g2d.setColor(new Color(0, 0, 0, 120));
            g2d.drawString(text, textX + 1, textY + 1);

            // 正文字色（红方，可按需要改成黑方）
            g2d.setColor(new Color(180, 30, 30));
            g2d.drawString(text, textX, textY);
    }
}
