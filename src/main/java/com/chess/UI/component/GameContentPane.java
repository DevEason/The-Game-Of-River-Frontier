package com.chess.UI.component;

import javax.swing.*;
import java.awt.*;

public class GameContentPane extends JPanel{
    private final Image chessBoard = Toolkit.getDefaultToolkit().
            getImage(getClass().getResource("/image/ChessBoard.jpg")).
            getScaledInstance(800,800,Image.SCALE_SMOOTH);
    @Override
    public void paintComponent(Graphics g){
        g.drawImage(chessBoard,
                200,0,this);
    }

}