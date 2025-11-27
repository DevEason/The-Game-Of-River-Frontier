package com.chess.UI.window;

import com.chess.Game.Data;
import com.chess.Game.Model.ChessBoard;
import com.chess.Game.Model.Piece;
import com.chess.UI.component.otherComponents.universalContentPane;
import com.chess.UI.component.panel.DisplayPanel;
import com.chess.UI.service.GameService;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;

import static com.chess.UI.window.HistoryWindow.getHistoryWindow;

public class GameWindow extends AbstractWindow<GameService> {
    public boolean seeHistory;
    public static int mouseX;
    public static int mouseY;
    AbstractWindow<?> parent;

    public GameWindow(String title, Boolean seeHistory, AbstractWindow<?> parent) {
        super(title, new Dimension(1200,837), false, GameService.class);
        this.seeHistory = seeHistory;
        this.parent = parent;
        setCloseAction(_ -> {
            this.hideWindow();
            if(seeHistory){
                getHistoryWindow().openWindow();
            }else {
                if (!service.isOver && !service.isStop) {
                    int result = JOptionPane.showConfirmDialog(
                        this,
                        "游戏还在进行，确定要暂停并退出吗？",
                        "退出确认",
                        JOptionPane.YES_NO_OPTION
                    );
                    if (result == JOptionPane.YES_OPTION) {
                        parent.openWindow();
                    }
                }else {
                    parent.openWindow();
                }
            }
        });
//        addMouseMotionListener(new MouseMotionAdapter() {
//            @Override
//            public void mouseMoved(MouseEvent e) {
//                mouseX = e.getX();
//                mouseY = e.getY();
//            }
//        });
        initWindowContent();
    }

    @Override
    protected void initWindowContent() {
        getContentPane().removeAll();
        setContentPane(new universalContentPane(Data.AccountInfo.Skin.Wooden_Background,
                null,null,0,0,1200,837,0,1,true));
        setLayout(new MigLayout("insets 0","1000[200]","[200]"));
        if(seeHistory){
            addComponent(this,"gameWindow.panel.displayPanel",
            new DisplayPanel(),"cell 0 0,grow");
        }else{
            setLayout(null);
            //否则就是新游戏，直接初始化棋子位置
            for(Piece piece : Piece.pieceList){
                addPiece(this,piece);
                piece.pieceComponent.setListener(GameWindow.this);
            }
        }


    }
}
