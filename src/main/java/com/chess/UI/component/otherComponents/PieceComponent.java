package com.chess.UI.component.otherComponents;

import com.chess.Game.Model.ChessBoard;
import com.chess.Game.Model.Part;
import com.chess.Game.Model.Piece;
import com.chess.Game.Model.Place;
import com.chess.UI.window.GameWindow;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.util.Arrays;

/**
 * 棋子组件
 */
public class PieceComponent extends JComponent {
    Piece piece;
    String text;
    Part part;

    private boolean isHover = false;
    private boolean isSelected = false;
    private boolean isActive = true;
    private int selectedX = 0;
    private int selectedY = 0;
    private int pieceCenterX = 0;
    private int pieceCenterY = 0;
    Container parent;

    private final int actualRadius = ChessBoard.PIECE_DIAMETER / 2;
    private final int displayedDiameter = ChessBoard.PIECE_DIAMETER - 8;
    private final int x = (ChessBoard.PIECE_DIAMETER - displayedDiameter) / 2;
    private final int y = (ChessBoard.PIECE_DIAMETER - displayedDiameter) / 2;
    private final Ellipse2D boundary = new Ellipse2D.Double(x,y, displayedDiameter, displayedDiameter);

    public PieceComponent(Piece piece){
        this.piece = piece;
        this.text = piece.name;
        this.part = piece.part;

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e){
                if(isActive){
                    isHover = true;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e){
                if(isActive){
                    isHover = false;
                    repaint();
                }
            }

            @Override
            public void mouseClicked(MouseEvent e){
                if(isActive){
                    if (SwingUtilities.isLeftMouseButton(e)) {
                        isSelected = !isSelected;
                        if (isSelected) {
                            //如果左键选中
                            selectedX = e.getX();
                            selectedY = e.getY();
                            getParent().setComponentZOrder(PieceComponent.this, 0);//置顶
                            notifyPieceChange(false);
                            GameWindow.gameContentPaneListener.showValidPlace(PieceComponent.this.piece);
                        }else{
                            //如果左键确认落子
                            Point nearestPoint = ChessBoard.getNearestGridPoint(new Point(pieceCenterX,pieceCenterY));
                            Point nearestValidPoint = ChessBoard.convertPlaceToPoint(universalContentPane.nearestValidPlace);
                            System.out.println("nearestPoint: " + ChessBoard.convertPointToPlace(nearestPoint));
                            System.out.println("nearestValidPoint: " + ChessBoard.convertPointToPlace(nearestValidPoint));
                            if(universalContentPane.nearestValidPlace != Place.NULL_PLACE){
                                System.out.println("valid");
                                setLocation(nearestValidPoint.x - actualRadius,nearestValidPoint.y - actualRadius);
                                pieceCenterX = nearestValidPoint.x;
                                pieceCenterY = nearestValidPoint.y;
                                piece.currentPlace = universalContentPane.nearestValidPlace;
                                Piece.updateCurrentPieces();
                                //add listOfPieces
                                //new move
                                //add listOfMove
                                //checkState
                                //if（）gameOver
                                //add listOfState
                                //currentPart取反
                                //add listOfPart
                            }else{
                                //调用报告不合法原因的方法
                                System.out.println("invalid");
                                isSelected = false;
                                Point p = ChessBoard.convertPlaceToPoint(piece.currentPlace);
                                setLocation(p.x - ChessBoard.PIECE_RADIUS, p.y - ChessBoard.PIECE_RADIUS);
                                repaint();
                            }
                            GameWindow.gameContentPaneListener.stopShowing();
                            notifyPieceChange(true);
                            System.out.println("currentPlace: " + piece.currentPlace);
                        }
                    } else if(SwingUtilities.isRightMouseButton(e)){
                        //如果左键选中棋子以后想取消选中，可以直接右键，棋子会直接回到上次的位置
                        System.out.println("取消");
                        isSelected = false;
                        repaint();
                        Point p = ChessBoard.convertPlaceToPoint(piece.currentPlace);
                        pieceCenterX = p.x;
                        pieceCenterY = p.y;
                        setLocation(pieceCenterX - ChessBoard.PIECE_RADIUS, pieceCenterY - ChessBoard.PIECE_RADIUS);
                        GameWindow.gameContentPaneListener.stopShowing();
                        notifyPieceChange(true);
                    }
                }

            }
        });

        //每个棋子都要在棋子通讯录注册(通过实现接口的方式来注册)
        //控制其中一个棋子选中后其他棋子都无相应，从根本上杜绝一次移动多个棋子的行为
        GameWindow.listeners.add(new GameWindow.PieceInnerListener() {
            @Override
            public void toInActivate(PieceComponent source) {
                if(source != PieceComponent.this){
                    isActive = false;
                }
            }

            @Override
            public void toActivate(PieceComponent source) {
                if(source != PieceComponent.this){
                    isActive = true;
                }
            }
        });
    }

    public void setMouseMoveListener(Container parent){
        this.parent = parent;
        new Thread(() -> {
            while(true){
                if(isSelected){
                    //实现棋子跟随
                    PointerInfo info = MouseInfo.getPointerInfo();
                    Point p = info.getLocation();
                    SwingUtilities.convertPointFromScreen(p, parent);
                    pieceCenterX = p.x - parent.getInsets().left - selectedX + actualRadius;
                    pieceCenterY = p.y - parent.getInsets().top - selectedY + actualRadius;
                    setLocation(pieceCenterX - actualRadius, pieceCenterY - actualRadius);
                    GameWindow.gameContentPaneListener.showNearestValidPlace(this.piece,new Point(pieceCenterX,pieceCenterY));
                    repaint();
                }
                //防止CPU过载
                try {
                    Thread.sleep(10);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        }).start();
    }

    //棋子之间的通信
    private void notifyPieceChange(boolean toActivate) {
        for (GameWindow.PieceInnerListener listener : GameWindow.listeners) {
            if(toActivate){
                listener.toActivate(PieceComponent.this);
            }else{
                listener.toInActivate(PieceComponent.this);
            }
        }
    }

    //设置碰撞箱为圆形（默认是矩形）
    @Override
    public boolean contains(int x, int y) {
        return boundary.contains(x, y);
    }

    //画画
    @Override
    public void paintComponent(Graphics g){
        Graphics2D g2d = (Graphics2D) g;
        //抗锯齿
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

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

        // 5. 文字
        Font font = getFont().deriveFont(Font.BOLD, displayedDiameter * 0.6f);
        g2d.setFont(font);
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(text);
        int textAscent = fm.getAscent();
        int textX = getWidth() / 2 - textWidth / 2;
        int textY = getHeight() / 2 + textAscent / 2 - 4;

        // 文字阴影
        g2d.setColor(new Color(0, 0, 0, 120));
        g2d.drawString(text, textX + 1, textY + 1);

        // 颜色
        if(part == Part.Red) g2d.setColor(new Color(180, 30, 30));
        else g2d.setColor(new Color(23, 22, 19));
        g2d.drawString(text, textX, textY);

        // 6.悬停和选中时高光
        if(isHover || isSelected){
            g2d.setColor(new Color(255, 255, 255, 98));
            g2d.fillOval(x,y, displayedDiameter, displayedDiameter);
        }

    }
}
