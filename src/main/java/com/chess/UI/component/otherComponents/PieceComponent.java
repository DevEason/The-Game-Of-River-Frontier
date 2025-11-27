package com.chess.UI.component.otherComponents;

import com.chess.Game.Model.ChessBoard;
import com.chess.Game.Model.Part;
import com.chess.UI.window.GameWindow;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.Ellipse2D;

/**
 * 棋子组件
 */
public class PieceComponent extends JComponent {
    String text;
    Part part;

    private boolean isHover = false;
    private boolean isSelected = false;
    private int selectedX = 0;
    private int selectedY = 0;

    private final int displayedDiameter = ChessBoard.PIECE_DIAMETER - 8;
    private final int x = (ChessBoard.PIECE_DIAMETER - displayedDiameter) / 2;
    private final int y = (ChessBoard.PIECE_DIAMETER - displayedDiameter) / 2;
    private final Ellipse2D boundary = new Ellipse2D.Double(x,y, displayedDiameter, displayedDiameter);

    public PieceComponent(String text, Part part){
        this.text = text;
        this.part = part;

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e){
                isHover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e){
                isHover = false;
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e){
                isSelected = !isSelected;
                if (isSelected) {
                    selectedX = e.getX();
                    selectedY = e.getY();
                    getParent().setComponentZOrder(PieceComponent.this,0);
                }
            }

            @Override
            public void mousePressed(MouseEvent e){
                if(SwingUtilities.isRightMouseButton(e)){
                    isSelected = false;
                }
            }
        });
    }

    public void setListener(GameWindow parent){
        new Thread(() -> {
            while(true){
                if(isSelected){
                    PointerInfo info = MouseInfo.getPointerInfo();
                    Point p = info.getLocation();
                    SwingUtilities.convertPointFromScreen(p, parent);
                    setLocation(p.x - selectedX - parent.getInsets().left, p.y -  selectedY - parent.getInsets().top);
                }
                try {
                    Thread.sleep(10);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        }).start();
//        parent.addMouseMotionListener(new MouseMotionAdapter() {
//            @Override
//            public void mouseMoved(MouseEvent e) {
//                if(isSelected){
//                    PieceComponent.this.setLocation(e.getX() - selectedX, e.getY() - selectedY);
//                }
//            }
//        });
    }

    @Override
    public boolean contains(int x, int y) {
        return boundary.contains(x, y);
    }

    @Override
    public void paintComponent(Graphics g){
        Graphics2D g2d = (Graphics2D) g;
        //抗锯齿
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        //坐标

        //棋子基色（稍微偏暖的象牙色）
        Color baseColor = new Color(245, 230, 196);
        Color edgeDark = new Color(210, 185, 145);
        Color highlight = new Color(255, 255, 255, 220);

        // 背景透明处理
        g2d.setComposite(AlphaComposite.SrcOver);

        // 1. 使用径向渐变模拟立体感
        float cx = getWidth() / 2f;
        float cy = y + displayedDiameter * 0.35f; // 高光偏上
        float radius = displayedDiameter / 2f;
        RadialGradientPaint bodyPaint = new RadialGradientPaint(
            new Point((int) cx, (int) cy),
            radius,
            new float[]{0f, 0.55f, 1f},
            new Color[]{ highlight, baseColor, edgeDark }
        );
        g2d.setPaint(bodyPaint);
        g2d.fillOval(x, y, displayedDiameter, displayedDiameter);

        // 2. 外圈描边（深色木纹边）
        g2d.setStroke(new BasicStroke(3f));
        g2d.setColor(new Color(140, 110, 80));
        g2d.drawOval(x, y, displayedDiameter, displayedDiameter);

        // 3. 内圈描边（稍细一点，增加层次）
        int innerMargin = 6;
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawOval(x + innerMargin, y + innerMargin,
                displayedDiameter - innerMargin * 2, displayedDiameter - innerMargin * 2);

        // 4. 上方高光弧（玻璃质感）
        Shape oldClip = g2d.getClip();
        g2d.setClip(new java.awt.geom.Ellipse2D.Double(x, y, displayedDiameter, displayedDiameter));
        g2d.setPaint(new GradientPaint(
                x, y, new Color(255, 255, 255, 160),
                x, y + displayedDiameter / 2f, new Color(255, 255, 255, 0)
        ));
        int highlightHeight = (int) (displayedDiameter * 0.55);
        g2d.fillOval(x + displayedDiameter / 8, y,
                (int) (displayedDiameter * 0.75), highlightHeight);
        g2d.setClip(oldClip);

        // 5. 文字（略带阴影）
        Font font = getFont().deriveFont(Font.BOLD, displayedDiameter * 0.6f);
        g2d.setFont(font);
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(text);
        int textAscent = fm.getAscent();
        int textX = getWidth() / 2 - textWidth / 2;
        int textY = getHeight() / 2 + textAscent / 2 - 4;

        // 阴影
        g2d.setColor(new Color(0, 0, 0, 120));
        g2d.drawString(text, textX + 1, textY + 1);

        // 颜色
        if(part == Part.Red) g2d.setColor(new Color(180, 30, 30));
        else g2d.setColor(new Color(23, 22, 19));
        g2d.drawString(text, textX, textY);

        // 6.悬停和选中时的高光
        if(isHover || isSelected){
            g2d.setColor(new Color(255, 255, 255, 98));
            g2d.fillOval(x,y, displayedDiameter, displayedDiameter);
        }

    }
}
