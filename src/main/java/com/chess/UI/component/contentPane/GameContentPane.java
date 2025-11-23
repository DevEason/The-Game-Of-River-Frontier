package com.chess.UI.component.contentPane;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class GameContentPane extends JPanel{
    private static final Image chessBoard = Toolkit.getDefaultToolkit().
            getImage(GameContentPane.class.getClassLoader().
                    getResource("image/ChessBoard.jpg")).
            getScaledInstance(800,800,Image.SCALE_SMOOTH);
    private static final int stripeHeight = 1;
    private static final int boardHeight = 800;
    private final ArrayList<Color> colorList = universalContentPane.generateRandomWoodenColor(stripeHeight,boardHeight);

    @Override
    public void paintComponent(Graphics g){
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        // 画木板桌面
        int index = 0;
        for (int y = 0; y < boardHeight; y += stripeHeight) {
            g2d.setColor(colorList.get(index++));
            g2d.fillRect(0, y, 200, stripeHeight);
            g2d.fillRect(1000, y, 200, stripeHeight);
        }
        //画棋盘
        g2d.drawImage(chessBoard,200,0,this);
    }

}