package com.chess.UI.window;

import com.chess.Game.Data;
import com.chess.Game.GameRecord.GameMode;
import com.chess.Game.Model.Part;
import com.chess.Game.Model.Piece;
import com.chess.UI.component.otherComponents.universalContentPane;
import com.chess.UI.component.panel.DisplayPanel;
import com.chess.UI.service.GameService;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

import static com.chess.UI.window.HistoryWindow.getHistoryWindow;

public class GameWindow extends AbstractWindow<GameService> {
    private final GameMode gameMode;
    AbstractWindow<?> parent;

    public GameWindow(GameMode gameMode, AbstractWindow<?> parent) {
        super(gameMode.toString(), new Dimension(1300,837), false, GameService.class);
        this.gameMode = gameMode;
        this.parent = parent;
        setCloseAction(_ -> {
            this.hideWindow();
            if(gameMode == GameMode.seeHistory){
                getHistoryWindow().openWindow();
                getHistoryWindow().initWindowContent();
            }else {
                if (!service.isOver && !service.isStop) {
                    int result = JOptionPane.showConfirmDialog(this, "游戏还在进行，确定要暂停并退出吗？", "退出确认", JOptionPane.YES_NO_OPTION);
                    if (result == JOptionPane.YES_OPTION) {parent.openWindow();}
                }else {
                    parent.openWindow();
                    service.initPieces(piece -> {
                        piece.pieceComponent.refreshPiece();
                    });
                    System.out.println(Data.data.listOfGameRecord.get(GameService.currentGameIndex));
                }
            }
        });
        initWindowContent();
    }

    @Override
    protected void initWindowContent() {
        getContentPane().removeAll();
        setContentPane(new universalContentPane(Data.AccountInfo.Skin.Wooden_Background,
                null,null,0,0,1300,837,0,1,
                true,gameMode == GameMode.seeHistory));
        if(gameMode == GameMode.seeHistory){
            //如果是查看已结束棋局的对战记录，那就是播放模式
            setLayout(new MigLayout("insets 0","1050[250]","[250]"));
            addComponent(this,"gameWindow.panel.displayPanel",
            new DisplayPanel(),"cell 0 0,grow");
        }else{
            setLayout(null);
            //如果同一个GameMode的上一局还未结束，就要恢复上次对战局面
            //...

            //如果同一个GameMode的上一局已结束，或者未结束但选择了新游戏，就开启新游戏
            //初始化棋子位置
            service.initPieces(piece -> {
                if(piece != Piece.Null_Piece){
                    addPiece(this,piece);
                    piece.pieceComponent.addMouseLocationMonitor(this);
                    piece.pieceComponent.setActive(piece.part == Part.Red);
                }
            });
            service.createNewGame(gameMode,0);
        }


    }

}
