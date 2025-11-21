package com.chess.UI.component.contentPane;

import javax.swing.*;
import java.awt.*;

public class GameContentPane extends JPanel{
    private static final Image chessBoard = Toolkit.getDefaultToolkit().
            getImage(GameContentPane.class.getClassLoader().getResource("image/ChessBoard.jpg")).
            getScaledInstance(800,800,Image.SCALE_SMOOTH);
    @Override
    public void paintComponent(Graphics g){
        g.drawImage(chessBoard,200,0,this);
    }

}